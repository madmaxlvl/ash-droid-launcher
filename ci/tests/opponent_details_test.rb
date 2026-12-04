# INFO reads active battlers on both sides and never chooses a turn.
require 'ostruct'
class PokemonPauseMenu_Scene; end
class PokeBattle_Scene; end
module PFDNative
  class << self; attr_accessor :packets, :queue; end
  self.packets=[]; self.queue=[]
  def self.session; '11111111-2222-3333-4444-555555555555'; end
  def self.publish(value); packets << value.lines(chomp:true).map { |v| v.unpack1('m0') }; true; end
end
module GameData
  class Move
    def self.try_get(id); OpenStruct.new(description:'Real move description'); end
  end
end
load File.expand_path('../../app/src/main/assets/pfd_bridge.rb',__dir__)
load File.expand_path('../../app/src/main/assets/adapters/battle.rb',__dir__)
PFDScene.define_singleton_method(:actions) { |_ctx| PFDNative.queue.shift || [] }
# Advance beyond the production 180ms metadata cache for live-data checks.
PFDScene.define_singleton_method(:clock) { @test_clock=(@test_clock || 0)+0.25 }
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
  def ability; OpenStruct.new(description:'Actual ability description'); end
  def abilityActive?; false; end
  def itemName; 'Actual held item'; end
  def moves; @moves ||= [OpenStruct.new(id: :EMBER,name:'Ember',type: :FIRE,pp:7,total_pp:25,baseDamage:40,accuracy:100,category:1,priority:0)]; end
end
def check(condition,message); raise message unless condition; $checks+=1; end
$checks=0
scene=PokeBattle_Scene.new
foe=ActiveBattler.new(1); partner=ActiveBattler.new(2); second=ActiveBattler.new(3)
scene.instance_variable_set(:@battle,OpenStruct.new(battlers:[ActiveBattler.new(0),foe,partner,second]))
window=OpenStruct.new(index:0)
texts=['Prompt','Fight','Bag','Pokémon','Run']
check(scene.pfd_command_input(0,window,texts,0).nil?,'Reading INFO changed command')
check(PFDNative.packets.last.any?{|row|row.start_with?("B\t1\tfoe\t")},'Active opponent was missing by default')
PFDNative.queue << [['opponent-stats','1']]
check(scene.pfd_command_input(0,window,texts,0).nil?,'Enabling details chose a turn')
check(scene.pfd_command_input(0,window,texts,0).nil?,'Reading details chose a turn')
rows=PFDNative.packets.last.drop_while { |v| v!='@PFD030_STATS' }.drop(1).map { |v| v.split("\t",-1) }.select { |row| row[0]=='B' && row[2]=='foe' }
check(rows.map{|row|row[1]}==['1','3'],'Allies were exposed as opponents or doubles were lost')
check(rows.first[1..14]==['1','foe','Live foe 1','19','23','53','BURN','71','49','83','62','46','FIRE/FLYING','Actual ability'],'Opponent values were invented or reordered')
extra=PFDNative.packets.last.map { |r| r.split("\t",-1) }
check(extra.include?(['A','1','Actual ability description','Actual held item','false']),'Ability/item live fields missing')
check(extra.include?(['M','1','0','Ember','FIRE','7','25','40','100','1','0','Real move description']),'Move attributes or description changed')
foe.moves[0].pp=2
scene.pfd_command_input(0,window,texts,0)
check(PFDNative.packets.last.any? { |r| r.start_with?("M\t1\t0\tEmber\tFIRE\t2\t") },'Live opponent PP did not update')
def foe.ability; raise 'Unsupported ability getter'; end
scene.pfd_command_input(0,window,texts,0)
check(PFDNative.packets.last.any? { |r| r.start_with?("B\t1\tfoe\tLive foe") },'Unsupported ability removed the valid stats')
check(PFDNative.packets.last.any? { |r| r.start_with?("A\t1\t\tActual held item") },'Unsupported ability description should be unknown')
foe.singleton_class.remove_method(:ability)
foe.hp=7;foe.attack=99
scene.pfd_command_input(0,window,texts,0)
row=PFDNative.packets.last.map { |r| r.split("\t",-1) }.find { |r| r[0]=='B' && r[1]=='1' }
check(row[5]=='7'&&row[8]=='99','Live changes were not exported')
def foe.spdef; raise 'Unsupported getter'; end
scene.pfd_command_input(0,window,texts,0)
check(PFDNative.packets.last.map { |r| r.split("\t",-1) }.find { |r| r[0]=='B' && r[1]=='1' }[11]=='','Unsupported attribute should stay unknown')
foe.hp=0
scene.pfd_command_input(0,window,texts,0)
check(PFDNative.packets.last.any? { |r| r.start_with?("B\t3\t") } && !PFDNative.packets.last.any? { |r| r.start_with?("B\t1\t") },'Fainted opponent did not leave details')
PFDNative.queue << [['opponent-stats','0'],['choose','2']]
check(scene.pfd_command_input(0,window,texts,0)==2,'Information toggle consumed or changed the actual command')
scene.pfd_command_input(0,window,texts,0)
check(PFDNative.packets.last.any?{|r|r.start_with?("B\t3\tfoe\t")},'An obsolete launcher setting hid INFO')
check(window.index==0&&partner.hp==23&&foe.attack==99,'Information mutated game selection or battlers')
puts "#{$checks} live battle INFO checks passed"
