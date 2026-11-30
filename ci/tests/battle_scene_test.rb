# Runs patched, separately fetched official scene loops with bounded engine fixtures.
require 'ostruct'
require 'tmpdir'
require 'fileutils'
class PokemonPauseMenu_Scene; end
module Graphics; def self.update; end; end
module Input
  LEFT=1;RIGHT=2;UP=3;DOWN=4;USE=5;BACK=6;ACTION=7;SPECIAL=8;F9=9
  @physical=[]
  def self.physical=(keys); @physical=keys; end
  def self.trigger?(key); @physical.include?(key); end
end
def pbPlayDecisionSE; end
def pbPlayCancelSE; end
def pbPlayCursorSE; end
root = File.expand_path(ARGV.fetch(0))
assets = File.expand_path('../../app/src/main/assets', __dir__)
checks = 0
Dir.mktmpdir('pfd-full-battle') do |temp|
  Dir.chdir(temp) do
    load File.join(assets, 'pfd_bridge.rb')
    FileUtils.mkdir_p(PFDScene::DIR)
    File.write(File.join(PFDScene::DIR, 'ready'), '11111111-2222-3333-4444-555555555555')
    queue = []
    PFDScene.define_singleton_method(:actions) { |_ctx| queue.shift || [] }
    %w[kanto hoenn].each do |edition|
      load File.join(root, edition, '008_Scene_Commands.rb')
      # Stub only rendering and the authoritative battle interface, not scene input loops.
      PokeBattle_Scene.class_eval do
        COMMAND_BOX=0 unless const_defined?(:COMMAND_BOX)
        FIGHT_BOX=1 unless const_defined?(:FIGHT_BOX)
        TARGET_BOX=2 unless const_defined?(:TARGET_BOX)
        def pbShowWindow(_which); end
        def pbSelectBattler(*_args); end
        def pbCreateTargetTexts(*_args); [nil, 'Enemy A', nil, 'Enemy B']; end
        def pbFirstTarget(*_args); 1; end
        def pbUpdate(_window)
          @test_frames = (@test_frames || 0) + 1
          raise 'Input loop did not return' if @test_frames > 100
        end
      end
      window = OpenStruct.new(index: 0, visible: true, shiftMode: 0)
      def window.setTexts(_texts); end
      def window.setIndexAndMode(index, mode); self.index=index; self.mode=mode; end
      def window.setDetails(_texts, _mode); end
      moves = [OpenStruct.new(id: :EMPTY_PP, name: 'Empty', type: :FIRE, pp: 0, total_pp: 10), OpenStruct.new(id: :READY, name: 'Ready', type: :WATER, pp: 4, total_pp: 15)]
      battle = OpenStruct.new(battlers: [OpenStruct.new(name: 'Fixture', moves: moves)])
      def battle.pbCanShift?(_i); false; end
      def battle.pbCanChooseMove?(_i, move, show); raise 'Validation would display messages' if show; move == 1; end
      def battle.pbRegisteredMegaEvolution?(_i); false; end
      scene = PokeBattle_Scene.new
      scene.instance_variable_set(:@sprites, {'commandWindow'=>window, 'fightWindow'=>window, 'targetWindow'=>window})
      scene.instance_variable_set(:@lastCmd, [0]);scene.instance_variable_set(:@lastMove, [0]);scene.instance_variable_set(:@battle, battle)
      Input.physical=[Input::RIGHT, Input::USE]
      queue.replace([[['choose','2']]])
      raise 'Touch/physical conflict changed chosen battle command' unless scene.pbCommandMenuEx(0, ['Prompt','Fight','Bag','Pokémon','Run'], 0) == 2
      checks += 1
      raise 'Bottom battle controls hid the original top window' unless window.visible
      checks += 1
      Input.physical=[]
      queue.replace([[['back','']], [['choose','9'],['choose','1']]])
      raise 'First action incorrectly accepted cancel or bad index' unless scene.pbCommandMenuEx(0, ['Prompt','Fight','Bag','Pokémon','Run'], 0) == 1
      checks += 1
      queue.replace([[['back','']]])
      raise 'Second action did not allow cancel' unless scene.pbCommandMenuEx(0, ['Prompt','Fight','Bag','Pokémon','Cancel'], 1) == -1
      checks += 1
      queue.replace([[['choose','0'],['mega',''],['shift','']], [['choose','1']], [['back','']]])
      yielded=[]
      scene.pbFightMenu(0, false) { |choice| yielded << choice; choice == -1 }
      raise 'Disabled move/special bypassed game or rejected move skipped its validator' unless yielded == [1,-1]
      checks += 1
      queue.replace([[['choose','2']], [['choose','3']]])
      raise 'Invalid double-battle target accepted' unless scene.pbChooseTarget(0, OpenStruct.new(num_targets:1)) == 3
      checks += 1
      queue.replace([[['choose','3']], [['choose','1']]])
      raise 'Group target restriction bypassed' unless scene.pbChooseTarget(0, OpenStruct.new(num_targets:2)) == 1
      checks += 1
      raise 'Finished battle context not retired' unless PFDScene.last_context && File.readlines(File.join(PFDScene::DIR,'state'), chomp: true)[2].unpack1('m0') == 'idle'
      checks += 1
    end
  end
end
puts "#{checks} checks against actual Kanto/Hoenn battle scene loops passed"
