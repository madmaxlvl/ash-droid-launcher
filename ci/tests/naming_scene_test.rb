# Executes each official, patched pbEntry loop. Only drawing/engine objects are fixtures.
require 'ostruct'
root,edition=ARGV
class Window_DrawableCommand; end
class PokemonPauseMenu_Scene; end
def _INTL(value); value; end
def pbPlayCursorSE; end
def pbPlayCancelSE; end
def pbSEPlay(_name); end
module Graphics
  class << self; attr_accessor :frames; end
  self.frames=0
  def self.frame_rate; 40; end
  def self.frame_count; frames; end
  def self.update; self.frames+=1;raise 'Naming did not finish' if frames>50; end
end
module Input
  UP=1;DOWN=2;LEFT=3;RIGHT=4;USE=5;BACK=6;SPECIAL=7;ACTION=8
  class << self; attr_accessor :sequence,:keys; end
  self.sequence=[];self.keys=[]
  def self.update; self.keys=sequence.shift || []; end
  def self.trigger?(key); keys.include?(key); end
  def self.repeat?(key); keys.include?(key); end
end
module PFDNative
  class << self; attr_accessor :packets; end
  self.packets=[]
  def self.session; '11111111-2222-3333-4444-555555555555'; end
  def self.publish(packet); packets << packet.lines(chomp:true).map { |v| v.unpack1('m0').force_encoding('UTF-8') };true; end
end
load File.expand_path('../../app/src/main/assets/pfd_bridge.rb',__dir__)
load File.join(root,edition,'024_UI_TextEntry.rb')
queue=[]
PFDScene.define_singleton_method(:actions) { |_ctx| queue.shift || [] }
class HelperFixture
  attr_accessor :text
  def initialize(value='');@text=value; end
  def insert(char);@text+=char; end
  def delete;@text=@text[0...-1]; end
  def length;@text.length; end
  def cursor;length;end
end
PokemonEntryScene2.class_eval do
  def pbUpdate;@sprites.each_value { |s| s.update if s.respond_to?(:update) }; end
  def pbUpdateOverlay; @test_refreshes=(@test_refreshes||0)+1; end
  def pbDoUpdateOverlay2;end
end
make=lambda do |text,min,max|
  scene=PokemonEntryScene2.new
  scene.instance_variable_set(:@helper,HelperFixture.new(text));scene.instance_variable_set(:@helptext,'Player name')
  scene.instance_variable_set(:@minlength,min);scene.instance_variable_set(:@maxlength,max)
  scene.instance_variable_set(:@mode,0);scene.instance_variable_set(:@cursorpos,0)
  cursor=OpenStruct.new(visible:true);def cursor.setCursorPos(value);@pos=value; end
  sprites={'cursor'=>cursor,'background'=>OpenStruct.new(visible:true),'bottomtab'=>OpenStruct.new(x:22,y:162),'toptab'=>OpenStruct.new(x:-482,y:162)}
  max.times{|i|sprites["blank#{i}"]=OpenStruct.new(visible:true)}
  scene.instance_variable_set(:@sprites,sprites)
  scene.instance_variable_set(:@bitmaps,Array.new(8){Object.new})
  Graphics.frames=0;Input.keys=[];Input.sequence=[];PFDNative.packets.clear
  scene
end
checks=0
scene=make.call('',1,2)
queue.replace([[['char','A']],[['char','b']],[['char','Z'],['done','']]])
raise 'Touch naming does not enforce the actual maximum' unless scene.pbEntry=='Ab';checks+=1
raise 'Touch naming hid original top-screen sprites' unless scene.instance_variable_get(:@sprites).reject{|key,_|key.start_with?('blank')||key.end_with?('tab')}.values.all?(&:visible);checks+=1
raise 'Native character focus was not published' unless PFDNative.packets.any? { |p| p[2]=='name' && p[10]=='A' };checks+=1
raise 'Naming did not retire its final context' unless PFDNative.packets.last[2]=='idle';checks+=1
scene=make.call('',1,1)
Input.sequence=[[Input::USE],[Input::USE]]
queue.clear
raise 'Native physical naming loop was replaced or lost cursor confirmation' unless scene.pbEntry=='A';checks+=1
scene=make.call('',1,2)
Input.sequence=[[Input::USE],[],[Input::ACTION],[Input::USE]]
queue.replace([[['name-key','0:1']],[],[],[]])
raise 'One touch plus simultaneous physical USE typed twice' unless scene.pbEntry=='B';checks+=1
scene=make.call('',0,3);queue.replace([[['cancel','']]])
raise 'Game-permitted cancel failed' unless scene.pbEntry=='';checks+=1
# The published table is the actual game table, including all spaces and accents.
scene=make.call('',1,2);queue.replace([[['name-tab','1'],['name-key','0:0']],[['name-key','1:1']],[['done','']]])
raise 'Tab selection or stale-tab key validation failed' unless scene.pbEntry=='b';checks+=1
packet=PFDNative.packets.reverse.find{|p|p[2]=='name'};fields=packet.drop(5)
raise 'Native layout extension missing' unless fields[6]=='@PFD_NAME_0310' && fields[7]=='1' && fields[10..12]==['13','5','4'];checks+=1
characters=PokemonEntryScene2.class_variable_get(:@@Characters)
raise 'Character tables were reordered or flattened' unless 4.times.all?{|i|fields[13+i*2]==characters[i][1] && fields[14+i*2]==characters[i][0].join};checks+=1
raise 'Touch did not move the native cursor onto the same key' unless scene.instance_variable_get(:@sprites)['cursor'].instance_variable_get(:@pos)==PokemonEntryScene2::OK;checks+=1
scene=make.call('',1,1);Input.sequence=[[Input::RIGHT],[Input::USE],[Input::USE]];queue.clear
raise 'Native physical cursor no longer owns naming input' unless scene.pbEntry=='B';checks+=1
raise 'Physical focus was not mirrored' unless PFDNative.packets.any?{|p|p[2]=='name' && p[10]=='B' && p[13]=='1'};checks+=1
scene=make.call('',1,2);queue.replace([[['name-key','0:0']],[['name-key','0:1']],[['name-key','0:2']],[['done','']]])
raise 'Touch full-name replacement differs from native naming' unless scene.pbEntry=='AC';checks+=1
scene=make.call('Ab',1,5);scene.pbUpdate
visible=scene.instance_variable_get(:@sprites).select{|k,v|k.start_with?('blank') && v.visible}.keys
raise 'Unused name slots still draw stray underline dashes' unless visible==['blank2'];checks+=1
ready=PFDScene.method(:ready?);PFDScene.define_singleton_method(:ready?){false};scene.pbUpdate
raise 'Original placeholders were not restored with DS disabled' unless scene.instance_variable_get(:@sprites).select{|k,_|k.start_with?('blank')}.values.all?(&:visible);checks+=1
PFDScene.define_singleton_method(:ready?,ready)
scene=make.call('',0,3);queue.replace([[['back','']]])
raise 'Optional naming Back was not handled' unless scene.pbEntry=='';checks+=1
puts "#{edition}: #{checks} real naming-loop/synchronized-keyboard assertions passed"
