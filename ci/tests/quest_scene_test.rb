# Exercise the original Questlog main loop, native filtering and native scrolling.
require 'ostruct'
root,edition=ARGV
class IconSprite;end
def _INTL(text,*args);text;end
module PFDScene
  class << self;attr_accessor :queue,:packets,:last_context;end
  self.queue=[];self.packets=[]
  def self.ready?;true;end
  def self.context;@count=(@count||0)+1;"123-#{@count}";end
  def self.safe(text);text.to_s;end
  def self.publish(kind,ctx,*fields);self.last_context=ctx;packets<<[kind,ctx,*fields];true;end
  def self.actions(ctx);action=queue.shift;action ? [action] : [];end
  def self.idle;self.last_context=nil;end
  def self.warn_once(stage,error);raise "#{stage}: #{error.message}";end
end
module Graphics;def self.update;$frames+=1;raise 'Quest loop did not exit' if $frames>25;end;end
module Input
  L=1;R=2;B=3;C=4;DOWN=5;UP=6
  class << self;attr_accessor :events;end
  def self.update;@event=events.shift;end
  def self.trigger?(key);@event==key;end
  def self.press?(key);@event==key;end
end
module Settings;HOENN=false;KANTO=true;end
load File.join(root,edition,'QuestsLogUI.rb')
Quest=Struct.new(:name,:completed,:type,:desc,:location)
$Trainer=OpenStruct.new(quests:(1..8).map{|i|Quest.new("Quest #{i}",false,:FIELD_QUEST,"Description #{i}","Location #{i}")}+[Quest.new('Finished',true,:FIELD_QUEST,'Done','Town')])
def quest_scene(actions,events=[])
  scene=Questlog.allocate
  {scene:0,main_menu_index:0,quest_list_menu_index:0,box:0,filtered_quests:[],modes:[SideQuestMode.new,CompletedQuestMode.new],current_mode:nil,scroll_timer:0,scroll_delay:6,sprites:{}}.each{|name,value|scene.instance_variable_set("@#{name}",value)}
  def scene.show_quest_list(index);@current_mode=@modes[index];@filtered_quests=@current_mode.filter_quests($Trainer.quests);@scene=1;end
  def scene.show_quest_detail;@opened=@filtered_quests[@quest_list_menu_index];@scene=2;end
  def scene.return_to_main;@scene=0;end
  def scene.deselect_current_quest;end
  def scene.select_current_quest;end
  def scene.refresh_quest_list;end
  def scene.animate_arrows;end
  def scene.animate_character;end
  PFDScene.queue=actions;Input.events=events;$frames=0;scene.send(:main_loop);scene
end
checks=0
before=Marshal.dump($Trainer.quests)
scene=quest_scene([['choose','0'],['scroll','6'],['choose','7'],['back','']])
raise 'Quest selection was not the native filtered quest' unless scene.instance_variable_get(:@opened).name=='Quest 8';checks+=1
raise 'Quest reading modified progress' unless Marshal.dump($Trainer.quests)==before;checks+=1
raise 'Quest categories/counts did not use the actual game filters' unless PFDScene.packets.any?{|p|p[2]==0&&p.drop(7).include?("0\tSide Quests\t8")};checks+=1
raise 'Quest detail did not report the actual text and location' unless PFDScene.packets.any?{|p|p[2]==2&&p.include?('Description 8')&&p.include?('Location 8')};checks+=1
scene=quest_scene([['choose','0'],nil,nil,nil],[nil,Input::DOWN,Input::B,Input::B])
raise 'Physical controls stopped using the native selection loop' unless scene.instance_variable_get(:@quest_list_menu_index)==1;checks+=1
scene=quest_scene([['choose','9999'],['finish-quest','0'],['back','']])
raise 'Forged actions changed quest progress' unless scene.instance_variable_get(:@scene)==0&&Marshal.dump($Trainer.quests)==before;checks+=1
$Trainer.quests[0].completed=true
quest_scene([['back','']])
raise 'Quest category counts failed to update from actual progress' unless PFDScene.packets.last.include?("0\tSide Quests\t7")&&PFDScene.packets.last.include?("1\tCompleted\t2");checks+=1
puts "#{edition}: #{checks} real Quest Log filtering/scroll/detail/progress assertions passed"
