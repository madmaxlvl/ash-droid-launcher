require 'ostruct'
module PFDScene
  class << self; attr_accessor :packets,:idles,:warnings; end
  self.packets=[];self.idles=0;self.warnings=[]
  def self.publish(*fields);packets<<fields;end
  def self.idle;self.idles+=1;end
  def self.warn_once(*fields);warnings<<fields;end
end
class PokemonSave_Scene
  class << self;attr_accessor :last;end
  attr_reader :ended
  def initialize;self.class.last=self;@viewport=OpenStruct.new(disposed?:false);@ended=false;end
  def pbEndScreen;@ended=true;end
end
class PokemonSaveScreen
  class << self;attr_accessor :result;end
  def initialize(scene);end
  def pbSaveScreen;raise 'fixture disk error' if self.class.result==:error;self.class.result;end
end
load File.expand_path('../../app/src/main/assets/adapters/save_exit.rb',__dir__)
$game_temp=OpenStruct.new(in_menu:false)
[true,false,:error].each_with_index do |result,index|
  PokemonSaveScreen.result=result;nonce="nonce-#{index}";PFDSaveExit036.run(Object.new,nonce)
  expected=result==true ? 'saved' : result==false ? 'not-saved' : 'failed'
  raise 'Missing native save result or matching nonce' unless PFDScene.packets.last==['save-exit-result','0-0',nonce,expected]
  raise 'Menu flag leaked' unless $game_temp.in_menu==false
  raise 'Native save scene leaked' unless PokemonSave_Scene.last.ended
end
raise 'Did not resume native state on all outcomes' unless PFDScene.idles==3
puts '10 save-exit success/cancel/error/nonce/cleanup assertions passed'

[true,false,:error].each do |result|
  $game_temp.to_title=false
  PokemonSaveScreen.result=result
  PFDSaveExit036.run(Object.new,'title-nonce',:title,true)
  raise 'Returned to title after a cancelled/failed save' unless $game_temp.to_title==(result==true)
  expected=result==true ? 'title' : result==false ? 'not-saved' : 'failed'
  raise 'Wrong title result' unless PFDScene.packets.last==['save-exit-result','0-0','title-nonce',expected]
  raise 'Title save leaked menu state' unless $game_temp.in_menu==false
end
$game_temp.to_title=false
PokemonSaveScreen.result=:error
PFDSaveExit036.run(Object.new,'no-save',:title,false)
raise 'Return without saving did not use the native title transition' unless $game_temp.to_title
raise 'Return without saving attempted a save' unless PFDScene.packets.last==['save-exit-result','0-0','no-save','title']
puts '11 title-return success/cancel/error/no-save assertions passed'
