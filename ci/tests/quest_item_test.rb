require 'ostruct'
class PokemonPauseMenu_Scene;end
module PFDQuests0312;end
module PFDNative
  class << self;attr_accessor :queue,:packets;end
  self.queue=[];self.packets=[]
  def self.session;'11111111-2222-3333-4444-555555555555';end
  def self.publish(value);packets<<value.lines(chomp:true).map{|line|line.unpack1('m0')};true;end
end
load File.expand_path('../../app/src/main/assets/pfd_bridge.rb',__dir__)
PFDScene.define_singleton_method(:actions){|_|PFDNative.queue.shift||[]}
$game_temp=OpenStruct.new(in_menu:false,in_battle:false,message_window_showing:false,moving_furniture:false)
$game_system=OpenStruct.new(menu_disabled:false,save_disabled:false)
$Trainer=OpenStruct.new(has_pokedex:false,party_count:1,pokenav:nil)
$PokemonBag=OpenStruct.new(owned:false)
def $PokemonBag.pbHasItem?(id);owned&&id==:NOTEBOOK;end
$game_player=OpenStruct.new(moving:false)
def $game_player.moving?;moving;end
$scene=Object.new
def $scene.pbMapInterpreterRunning?;false;end
def $scene.pbInBugContest?;false;end
def $scene.pbInSafari?;false;end
def $scene.pbQuestlog;raise 'Native menu flag missing' unless $game_temp.in_menu;@opened=(@opened||0)+1;end
PFDScene.field($scene);raise 'Quest book unlocked without owning the item' if PFDNative.packets.last.include?('QUESTS|Quest Log')
$PokemonBag.owned=true;PFDScene.field($scene);raise 'Owned Notebook was not available' unless PFDNative.packets.last.include?('QUESTS|Quest Log')
$game_player.moving=true;PFDNative.queue<<[['open','QUESTS']];PFDScene.field($scene)
$PokemonBag.owned=false;$game_player.moving=false;PFDScene.field($scene);raise 'Queued Quest Log bypassed item ownership' if $scene.instance_variable_get(:@opened)
$PokemonBag.owned=true;PFDNative.queue<<[['open','QUESTS']];PFDScene.field($scene)
raise 'Quest shortcut did not invoke the actual book interface once' unless $scene.instance_variable_get(:@opened)==1
raise 'Native menu state was not restored' unless $game_temp.in_menu==false
puts '5 Quest Log ownership/native-entry/queued-restriction assertions passed'
