# Host-side behavioral checks of the shipped adapters. Fixtures are never game data.
require 'tmpdir'
require 'fileutils'
require 'ostruct'

class PokemonPauseMenu_Scene
  def pbShowCommands(_commands); :native; end
end
class PokemonParty_Scene; end
class PokemonBag_Scene; end
class PokemonEntryScene2
  OK=-1; BACK=-2; MODE1=-6; ROWS=5; COLUMNS=1
  @@Characters = [[%w[A B a b] + [' '], 'Letters']]
  def pbEntry; :native; end
  def pbUpdate; end
  def pbUpdateOverlay; end
end
module Graphics
  def self.update
    @frames = (@frames || 0) + 1
    raise 'Adapter loop failed to return' if @frames > 100
  end
end
module Input
  BACK = 1; USE = 2; UP = 3; DOWN = 4
  def self.update; end
  def self.trigger?(_key); false; end
  def self.repeat?(_key); false; end
end
def pbPlayCloseMenuSE; end
def pbPlayDecisionSE; end
def pbPlayCursorSE; end
def pbPlayCancelSE; end
def pbSEPlay(_name); end
def pbUpdateSceneMap; end
def pbBottomRight(_window); end
def pbBottomLeft(_window); end
class Window_CommandPokemonColor
  attr_accessor :index, :z, :visible
  def initialize(_commands); @index=0; @visible=true; end
  def update; end
  def disposed?; !!@disposed; end
  def dispose; @disposed=true; end
end
module GameData
  module Species
    def self.icon_filename_from_pokemon(_pokemon); raise 'Optional icon unavailable'; end
  end
  module Item
    def self.get(item); OpenStruct.new(name: item.to_s); end
    def self.icon_filename(_item); raise 'Optional icon unavailable'; end
  end
end
class PokemonBag
  def self.pocketNames; [nil, 'Items', 'Medicine']; end
  def self.numPockets; 2; end
end

ASSETS = File.expand_path('../../app/src/main/assets', __dir__)
$assertions = 0
def check(condition, message)
  raise message unless condition
  $assertions += 1
end
def packet(path, values)
  File.binwrite(path, values.map { |value| [value].pack('m0') }.join("\n") + "\n")
end

Dir.mktmpdir('pfd-adapter-test') do |root|
  Dir.chdir(root) do
    load File.join(ASSETS, 'pfd_bridge.rb')
    %w[party bag naming].each { |name| load File.join(ASSETS, 'adapters', "#{name}.rb") }
    FileUtils.mkdir_p(PFDScene::DIR)
    token = '11111111-2222-3333-4444-555555555555'
    File.write(File.join(PFDScene::DIR, 'ready'), token)
    check(PFDScene.ready?, 'Live Android session not recognized')
    ctx = PFDScene.context
    check(PFDScene.publish('choices', ctx, 0, 'Fixture', 'Use', 'Cancel'), 'Publication failed')
    state = File.readlines(File.join(PFDScene::DIR, 'state'), chomp: true).map { |v| v.unpack1('m0') }
    check(state[0, 4] == [token, '2', 'choices', ctx], 'Wire protocol/session/context changed')
    packet(File.join(PFDScene::DIR, 'a.cmd'), ['wrong-session', ctx, 'choose', '0'])
    packet(File.join(PFDScene::DIR, 'b.cmd'), [token, 'wrong-context', 'choose', '0'])
    packet(File.join(PFDScene::DIR, 'c.cmd'), [token, ctx, 'choose', '1'])
    check(PFDScene.actions(ctx) == [['choose', '1']], 'Stale session/context command was accepted')
    check(Dir.glob(File.join(PFDScene::DIR, '*.cmd')).empty?, 'Consumed commands were retained')
    PFDScene.instance_variable_set(:@scanned, 0)
    check(PFDScene.actions(ctx).empty?, 'Command was executed twice')
    File.utime(Time.now - 10, Time.now - 10, File.join(PFDScene::DIR, 'ready'))
    PFDScene.instance_variable_set(:@checked, 0)
    check(!PFDScene.ready?, 'Expired session is still active')
    check(PokemonPauseMenu_Scene.new.pbShowCommands(['Fixture']) == :native, 'Native menu fallback failed')
    File.write(File.join(PFDScene::DIR, 'ready'), token)
    PFDScene.instance_variable_set(:@checked, 0)

    # Feed actual production loops a finite sequence; publication and validation stay real.
    wire_actions = PFDScene.method(:actions)
    queue = []
    PFDScene.define_singleton_method(:actions) { |_context| queue.shift || [] }
    window = OpenStruct.new(index: 0, visible: true)
    def window.resizeToFit(_commands); end
    def window.update; end
    def window.disposed?; false; end
    $PokemonTemp = OpenStruct.new(menuLastChoice: 0)
    scene = PokemonPauseMenu_Scene.new
    scene.instance_variable_set(:@sprites, { 'cmdwindow' => window })
    queue << [['choose', '-1'], ['choose', '9'], ['choose', '0x'], ['choose', '1']]
    check(scene.pbShowCommands(['First', 'Second']) == 1, 'Pause command index was not validated')
    check($PokemonTemp.menuLastChoice == 1, 'Pause choice not returned to game state')
    check(window.visible && window.index == 1, 'Top pause menu must stay visible and match the touch selection')
    queue << [['choose', '4'], ['choose', '1']]
    check(PFDScene.choose_commands('Fixture', ['Use', 'Cancel']) {} == 1, 'Context choices bypassed index bounds')
    queue << [['back', '']]
    check(PFDScene.choose_commands('Fixture', ['Use']) {} == -1, 'Context cancel failed')

    pokemon = OpenStruct.new(name: 'Fixture', level: 5, hp: 8, totalhp: 12, status: 'NONE', item: nil)
    def pokemon.egg?; false; end
    party = PokemonParty_Scene.new
    party.instance_variable_set(:@pfd_party_context, PFDScene.context)
    party.instance_variable_set(:@party, [pokemon])
    party.instance_variable_set(:@sprites, { 'pokemon0' => OpenStruct.new(selected: false) })
    party.instance_variable_set(:@activecmd, 0)
    queue << [['choose', '-1'], ['choose', '1']]
    check(party.pfd_party_input.nil?, 'Party accepted an absent Pokémon')
    queue << [['choose', '0']]
    check(party.pfd_party_input == [0], 'Party did not return the game slot')
    party.instance_variable_set(:@multiselect, true)
    queue << [['choose', '0']]
    check(party.pfd_party_input.nil? && queue.length == 1, 'Multiselect must retain native rules/UI')
    queue.clear

    bag = PokemonBag_Scene.new
    bag.instance_variable_set(:@pfd_bag_context, PFDScene.context)
    bag.instance_variable_set(:@filterlist, [nil, [1]])
    model = OpenStruct.new
    def model.setChoice(pocket, index); @choice = [pocket, index]; end
    bag.instance_variable_set(:@bag, model)
    def bag.pbRefresh; end
    itemwindow = OpenStruct.new(pocket: 1, index: 0, sorting: false)
    def itemwindow.item; :ELIGIBLE_ITEM; end
    pocket = [[:INELIGIBLE_ITEM, 5], [:ELIGIBLE_ITEM, 2]]
    queue << [['choose', '1']]
    check(bag.pfd_bag_input(itemwindow, pocket).nil?, 'Filtered-out item was selectable')
    queue << [['choose', '0']]
    check(bag.pfd_bag_input(itemwindow, pocket) == ['choose', :ELIGIBLE_ITEM], 'Bag bypassed native filtered window.item')
    queue << [['pocket', 'right']]
    check(bag.pfd_bag_input(itemwindow, pocket) == ['pocket', 'right'], 'Pocket navigation was not routed to native logic')
    # Physical pocket changes and native sorting invalidate queued touch commands.
    PFDScene.define_singleton_method(:actions) { |context| wire_actions.call(context) }
    previous_context = bag.instance_variable_get(:@pfd_bag_context)
    packet(File.join(PFDScene::DIR, 'pocket.cmd'), [token, previous_context, 'choose', '0'])
    itemwindow.pocket = 2
    bag.instance_variable_set(:@filterlist, [nil, [1], [0]])
    PFDScene.instance_variable_set(:@scanned, 0)
    check(bag.pfd_bag_input(itemwindow, [[:NEXT_POCKET_ITEM, 1]]).nil?, 'Old pocket command selected a new pocket item')
    check(bag.instance_variable_get(:@pfd_bag_context) != previous_context, 'Pocket change retained a stale command context')
    previous_context = bag.instance_variable_get(:@pfd_bag_context)
    itemwindow.sorting = true
    check(bag.pfd_bag_input(itemwindow, pocket).nil?, 'Native sorting mode was intercepted')
    check(bag.instance_variable_get(:@pfd_bag_context) != previous_context, 'Sorting retained old touch commands')
    state = File.readlines(File.join(PFDScene::DIR, 'state'), chomp: true).map { |v| v.unpack1('m0') }
    check(state[2] == 'idle', 'Sorting did not retire the stale touch menu')
    packet(File.join(PFDScene::DIR, 'sort.cmd'), [token, previous_context, 'choose', '0'])
    itemwindow.sorting = false
    PFDScene.instance_variable_set(:@scanned, 0)
    check(bag.pfd_bag_input(itemwindow, [[:NEXT_POCKET_ITEM, 1]]).nil?, 'A stale sorting command was executed on resume')
    PFDScene.define_singleton_method(:actions) { |_context| queue.shift || [] }

    helper = OpenStruct.new(text: '')
    def helper.length; text.length; end
    def helper.insert(char); self.text += char; end
    def helper.delete; self.text = text[0...-1]; end
    naming = PokemonEntryScene2.new
    naming.instance_variable_set(:@helper, helper)
    cursor=OpenStruct.new
    def cursor.setCursorPos(value);@position=value;end
    naming.instance_variable_set(:@sprites, {'cursor'=>cursor})
    naming.instance_variable_set(:@mode,0)
    naming.instance_variable_set(:@minlength, 1)
    naming.instance_variable_set(:@maxlength, 2)
    naming.instance_variable_set(:@helptext, 'Fixture name')
    queue << [['char', 'BAD'], ['char', 'Z'], ['done', ''], ['char', 'A'], ['char', 'b'], ['char', 'A'], ['done', '']]
    check(PFDNaming028.input(naming) == [:done, 'Ab'], 'Naming ignored character/min/max constraints')
  end
end
puts "#{$assertions} Ruby adapter assertions passed"
