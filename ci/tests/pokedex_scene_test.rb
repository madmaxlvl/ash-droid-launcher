# Run the actual pinned game loops with rendering-only methods stubbed.
require 'ostruct'
root,edition=ARGV
class Window_DrawableCommand;end
class SpriteWrapper;end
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
module Graphics
  def self.update;$frames+=1;raise 'Native loop did not exit' if $frames>30;end
end
module Input
  ACTION=1;SPECIAL=2;BACK=3;USE=4;UP=5;DOWN=6;LEFT=7;RIGHT=8;AUX1=9;AUX2=10
  def self.update;end
  def self.trigger?(key);false;end
end
module Pokemon;def self.play_cry(*args);end;end
module GameData
  module Species;def self.get(id);OpenStruct.new(name:"Species #{id}",id_number:id);end;end
end
def pbPlayDecisionSE;end
def pbPlayCloseMenuSE;end
def pbPlayCursorSE;end
load File.join(root,edition,'003_UI_Pokedex_Main.rb')
load File.join(root,edition,'004_UI_Pokedex_Entry.rb')
$Trainer=Object.new
def $Trainer.seen?(id);id!=99;end
def $Trainer.owned?(id);id==1;end
$PokemonGlobal=OpenStruct.new(pokedexIndex:[0])
Window=Struct.new(:index,:commands) do
  def species;commands[index][0];end
end
def list_scene(queue,initial=0)
  scene=PokemonPokedex_Scene.allocate
  list=(1..20).map{|id|[id,"Species #{id}",0,0,id+1,0]}
  scene.instance_variable_set(:@dexlist,list)
  scene.instance_variable_set(:@sprites,{'pokedex'=>Window.new(initial,list)})
  def scene.pbActivateWindow(*args);yield;end
  def scene.pbUpdate;end
  def scene.pbGetSavePositionIndex;0;end
  def scene.pbRefresh;@refreshes=(@refreshes||0)+1;end
  def scene.pbDexEntry(index);(@opened||=[])<<index;end
  def scene.opened;@opened||[];end
  PFDScene.queue=queue;$frames=0;scene.pbPokedex;scene
end
checks=0
scene=list_scene([['scroll','12'],['choose','12'],['back','']])
raise 'Bottom scroll did not move the native list index' unless scene.instance_variable_get(:@sprites)['pokedex'].index==12;checks+=1
raise 'Bottom row did not open the actual native entry index' unless scene.opened==[12];checks+=1
raise 'Native saved cursor was not kept synchronized' unless $PokemonGlobal.pokedexIndex[0]==12;checks+=1
raise 'Published names/counts do not come from the native list' unless PFDScene.packets.any?{|p|p[0]=='pokedex'&&p[3]==20&&p.drop(6).any?{|row|row.to_s.include?("Species 13")}};checks+=1
scene=list_scene([['scroll','12'],['scroll','12'],['back','']]);raise 'Scroll escaped the end of the list' unless scene.instance_variable_get(:@sprites)['pokedex'].index==19;checks+=1
scene=list_scene([['scroll','-12'],['choose','9999'],['choose','evil'],['back','']]);raise 'Forged list selection was accepted' unless scene.opened.empty?&&scene.instance_variable_get(:@sprites)['pokedex'].index==0;checks+=1
entry=PokemonPokedexInfo_Scene.allocate
entry.instance_variable_set(:@dexlist,(1..4).map{|id|[id,"Species #{id}",0,0,id,0]})
entry.instance_variable_set(:@index,0);entry.instance_variable_set(:@species,1);entry.instance_variable_set(:@page,1);entry.instance_variable_set(:@endscene,false)
def entry.pbUpdate;end
def entry.updateBlackListInstructionIcons;end
def entry.changeEntryPage;@read_more=true;end
def entry.handleVerticalInput(direction);direction>0 ? pbGoToNext : pbGoToPrevious;true;end
def entry.drawPage(page);@species=@dexlist[@index][0];end
PFDScene.queue=[['dex-next',''],['dex-right',''],['dex-left',''],['dex-use',''],['back','']];$frames=0
result=entry.pbScene
raise 'Entry navigation did not use the original next-species method' unless result==1;checks+=1
raise 'Entry page navigation diverged' unless entry.instance_variable_get(:@page)==1;checks+=1
raise 'Read More did not call the native entry-page action' unless entry.instance_variable_get(:@read_more);checks+=1
raise 'Entry snapshots did not reflect the selected native species' unless PFDScene.packets.any?{|p|p[0]=='dex-entry'&&p[5]=='Species 2'};checks+=1
puts "#{edition}: #{checks} real Pokédex list/entry/scroll/bounds assertions passed"
