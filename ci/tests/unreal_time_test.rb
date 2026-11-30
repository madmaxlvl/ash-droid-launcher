# Executes the patched official map and the full official UnrealTime script in
# their real load order. Only rendering, input and unrelated engine objects are
# fixtures. This is a Ruby integration test, not a gameplay test.
require 'ostruct'
patched, reference, edition = ARGV
raise 'Expected patched root, reference root and edition' unless edition
SWITCH_TIME_PAUSED = 1
class Game_Temp
  attr_accessor :player_transferring, :transition_processing, :to_title,
    :message_window_showing, :moving_furniture, :menu_calling, :debug_calling
end
class PokeBattle_Scene
  attr_reader :test_updates
  def pbGraphicsUpdate; @test_updates = (@test_updates || 0) + 1; end
end
module PFDScene
  class << self; attr_accessor :test_fields; end
  self.test_fields = 0
  def self.field(_scene); self.test_fields += 1; end
end
module Graphics
  def self.frame_rate; 40; end
  def self.frame_count; 0; end
end
module Input
  USE=1;BACK=2;SPECIAL=3;F9=4;JUMPDOWN=5;JUMPUP=6
  def self.trigger?(_key); false; end
  def self.press?(_key); false; end
end
class EngineFrameFixture
  attr_reader :updates
  def update; @updates = (@updates || 0) + 1; end
  def moving?; false; end
end
$game_temp = Game_Temp.new
$game_switches = Hash.new(false)
$game_variables = Hash.new(0)
$PokemonTemp = OpenStruct.new
$game_player = EngineFrameFixture.new
$game_system = EngineFrameFixture.new
$game_screen = EngineFrameFixture.new
$map_interpreter_fixture = EngineFrameFixture.new
load File.join(patched, edition, '002_Scene_Map.rb')
Scene_Map.class_eval do
  def pbMapInterpreter; $map_interpreter_fixture; end
  def pbMapInterpreterRunning?; false; end
  def updateMaps; @test_map_updates = (@test_map_updates || 0) + 1; end
  def updateSpritesets; end
  attr_reader :test_map_updates
end
load File.join(reference, edition, 'UnrealTime.rb')
$PokemonGlobal = PokemonGlobalMetadata.new
scene = Scene_Map.new
300.times { scene.update }
raise 'Map update did not run exactly once per frame' unless scene.test_map_updates == 300
raise 'Real-time tick did not run exactly once per frame' unless $PokemonGlobal.newFrameCount == 300
raise 'DS bridge did not run exactly once per map frame' unless PFDScene.test_fields == 300
raise 'Native player/system/screen updates changed' unless [$game_player, $game_system, $game_screen].all? { |o| o.updates == 300 }
scene.miniupdate
raise 'Dialogue miniupdate no longer advances time once' unless $PokemonGlobal.newFrameCount == 301
raise 'Dialogue miniupdate incorrectly publishes overworld' unless PFDScene.test_fields == 300
battle = PokeBattle_Scene.new
battle.pbGraphicsUpdate
raise 'Battle time hook changed' unless $PokemonGlobal.newFrameCount == 302 && battle.test_updates == 1
$game_switches[SWITCH_TIME_PAUSED] = true
scene.update
raise 'Paused clock advanced' unless $PokemonGlobal.newFrameCount == 302
raise 'Paused clock blocked map or DS updates' unless scene.test_map_updates == 302 && PFDScene.test_fields == 301
puts "#{edition}: 9 map/UnrealTime integration assertions passed (300 consecutive map frames)"
