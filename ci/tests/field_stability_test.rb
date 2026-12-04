# Production bridge, authoritative game-state fixtures, no renderer or game save.
require 'ostruct'
class PokemonPauseMenu_Scene; end
module PFDNative
  class << self; attr_accessor :packets, :queue; end
  self.packets=[];self.queue=[]
  def self.session; '11111111-2222-3333-4444-555555555555'; end
  def self.publish(value); packets << value.lines(chomp:true).map { |v| v.unpack1('m0') };true; end
end
load File.expand_path('../../app/src/main/assets/pfd_bridge.rb',__dir__)
PFDScene.define_singleton_method(:actions) { |_ctx| PFDNative.queue.shift || [] }
$game_temp=OpenStruct.new(in_battle:false,in_menu:false,message_window_showing:false,moving_furniture:false,menu_calling:false)
$game_system=OpenStruct.new(menu_disabled:false,save_disabled:false)
$Trainer=OpenStruct.new(has_pokedex:true,pokedex:OpenStruct.new(accessible_dexes:[0]),party_count:1,has_pokegear:true)
$game_player=OpenStruct.new(moving:false)
def $game_player.moving?; moving; end
$scene=Object.new
def $scene.pbMapInterpreterRunning?; false; end
def $scene.pbInBugContest?; false; end
def $scene.pbInSafari?; false; end
checks=0
300.times do |i|
  $game_player.moving=(i%5!=0)
  PFDScene.field($scene)
end
raise 'Walking switched between idle and field' unless PFDNative.packets.map { |p| p[2] }.uniq==['field'];checks+=1
raise 'Walking retired or recreated the menu context' unless PFDNative.packets.map { |p| p[3] }.uniq.length==1;checks+=1
context=PFDScene.last_context
$game_player.moving=true
PFDNative.queue << [['open','BAG']]
PFDScene.field($scene)
raise 'A mid-step tap opened a menu before the legal frame' if $game_temp.menu_calling;checks+=1
PFDScene.field($scene)
raise 'A queued mid-step action changed the visible context' unless PFDScene.last_context==context;checks+=1
$game_player.moving=false
PFDScene.field($scene)
raise 'Queued tap did not reach the native Bag action' unless $game_temp.menu_calling && PFDScene.pending=='BAG';checks+=1
$game_temp.menu_calling=false;PFDScene.pending=nil
PFDScene.field($scene)
raise 'Tap executed twice' if $game_temp.menu_calling;checks+=1
$game_player.moving=true;PFDNative.queue << [['open','SAVE']];PFDScene.field($scene)
$game_temp.message_window_showing=true;PFDScene.field($scene)
raise 'Dialogue did not retire the overworld menu' unless PFDNative.packets.last[2]=='idle';checks+=1
$game_temp.message_window_showing=false;$game_player.moving=false;PFDScene.field($scene)
raise 'A tap from before dialogue was replayed' if $game_temp.menu_calling;checks+=1
$game_player.moving=true;PFDNative.queue << [['open','POKEMON']];PFDScene.field($scene)
$Trainer.party_count=0;$game_player.moving=false;PFDScene.field($scene)
raise 'Game progression restrictions changed after queueing but were bypassed' if $game_temp.menu_calling;checks+=1
$game_temp.menu_calling=false;PFDScene.pending=nil
PFDNative.queue << [['open','MENU']];PFDScene.field($scene)
raise 'Game Menu must open the native menu without choosing a command' unless $game_temp.menu_calling && PFDScene.pending.nil?;checks+=1
$game_temp.menu_calling=false;PFDScene.field($scene)
raise 'Native menu request repeated' if $game_temp.menu_calling;checks+=1
PFDScene.publish('battle','123-999','0','Fight');count=PFDNative.packets.length
$game_temp.in_battle=true;PFDScene.field($scene)
raise 'Map refresh overwrote the current battle controls' unless PFDNative.packets.length==count;checks+=1
puts "#{checks} movement/context/action assertions passed (300 movement frames)"
