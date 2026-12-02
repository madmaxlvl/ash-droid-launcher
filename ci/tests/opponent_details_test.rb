# Optional information uses the active game's battlers and never chooses a turn.
require 'ostruct'
class PokemonPauseMenu_Scene; end
class PokeBattle_Scene; end
module PFDNative
  class << self; attr_accessor :packets, :queue; end
  self.packets=[]; self.queue=[]
  def self.session; '11111111-2222-3333-4444-555555555555'; end
  def self.publish(value); packets << value.lines(chomp:true).map { |v| v.unpack1('m0') }; true; end
end
load File.expand_path('../../app/src/main/assets/pfd_bridge.rb',__dir__)
load File.expand_path('../../app/src/main/assets/adapters/battle.rb',__dir__)
PFDScene.define_singleton_method(:actions) { |_ctx| PFDNative.queue.shift || [] }
class ActiveBattler
  attr_accessor :index, :hp, :attack
  def initialize(index); @index=index;@hp=23;@attack=71; end
  def opposes?(i=0); (@index & 1)!=(i & 1); end
  def fainted?; hp<=0; end
  def name; "Live foe #{@index}"; end
  def level; 19; end
  def totalhp; 53; end
  def status; :BURN; end
  def defense; 49; end
  def spatk; 83; end
  def spdef; 62; end
  def speed; 46; end
  def pbTypes; [:FIRE,:FLYING]; end
  def abilityName; 'Actual ability'; end
end
def check(condition,message); raise message unless condition; $checks+=1; end
$checks=0
scene=PokeBattle_Scene.new
foe=ActiveBattler.new(1); partner=ActiveBattler.new(2); second=ActiveBattler.new(3)
scene.instance_variable_set(:@battle,OpenStruct.new(battlers:[ActiveBattler.new(0),foe,partner,second]))
window=OpenStruct.new(index:0)
texts=['Prompt','Fight','Bag','Pokémon','Run']
check(scene.pfd_command_input(0,window,texts,0).nil?,'Disabled details changed command')
check(PFDNative.packets.last.last=='@PFD030_STATS','Disabled-by-default mode exported opponents')
PFDNative.queue << [['opponent-stats','1']]
check(scene.pfd_command_input(0,window,texts,0).nil?,'Enabling details chose a turn')
check(scene.pfd_command_input(0,window,texts,0).nil?,'Reading details chose a turn')
rows=PFDNative.packets.last.drop_while { |v| v!='@PFD030_STATS' }.drop(1).map { |v| v.split("\t",-1) }
check(rows.map(&:first)==['1','3'],'Allies were exposed as opponents or doubles were lost')
check(rows.first==['1','Live foe 1','19','23','53','BURN','71','49','83','62','46','FIRE / FLYING','Actual ability'],'Opponent values were invented or reordered')
foe.hp=7;foe.attack=99
scene.pfd_command_input(0,window,texts,0)
row=PFDNative.packets.last[-2].split("\t",-1)
check(row[3]=='7'&&row[6]=='99','Live changes were not exported')
def foe.spdef; raise 'Unsupported getter'; end
scene.pfd_command_input(0,window,texts,0)
check(PFDNative.packets.last[-2].split("\t",-1)[9]=='','Unsupported attribute should stay unknown')
foe.hp=0
scene.pfd_command_input(0,window,texts,0)
check(PFDNative.packets.last.last.split("\t").first=='3','Fainted opponent did not leave details')
PFDNative.queue << [['opponent-stats','0'],['choose','2']]
check(scene.pfd_command_input(0,window,texts,0)==2,'Information toggle consumed or changed the actual command')
scene.pfd_command_input(0,window,texts,0)
check(PFDNative.packets.last.last=='@PFD030_STATS','Turning details off retained exported attributes')
check(window.index==0&&partner.hp==23&&foe.attack==99,'Information mutated game selection or battlers')
puts "#{$checks} optional live-opponent checks passed"
