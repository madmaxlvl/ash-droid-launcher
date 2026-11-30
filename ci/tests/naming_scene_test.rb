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
  def self.publish(packet); packets << packet.lines(chomp:true).map { |v| v.unpack1('m0') };true; end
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
end
PokemonEntryScene2.class_eval do
  def pbUpdate;@sprites.each_value { |s| s.update if s.respond_to?(:update) }; end
  def pbUpdateOverlay; @test_refreshes=(@test_refreshes||0)+1; end
  def pbMoveCursor; false; end
end
make=lambda do |text,min,max|
  scene=PokemonEntryScene2.new
  scene.instance_variable_set(:@helper,HelperFixture.new(text));scene.instance_variable_set(:@helptext,'Player name')
  scene.instance_variable_set(:@minlength,min);scene.instance_variable_set(:@maxlength,max)
  scene.instance_variable_set(:@mode,0);scene.instance_variable_set(:@cursorpos,0)
  cursor=OpenStruct.new(visible:true);def cursor.setCursorPos(value);@pos=value; end
  scene.instance_variable_set(:@sprites,{'cursor'=>cursor,'background'=>OpenStruct.new(visible:true)})
  Graphics.frames=0;Input.keys=[];Input.sequence=[];PFDNative.packets.clear
  scene
end
checks=0
scene=make.call('',1,2)
queue.replace([[['char','A']],[['char','b']],[['char','Z'],['done','']]])
raise 'Touch naming does not enforce the actual maximum' unless scene.pbEntry=='Ab';checks+=1
raise 'Touch naming hid original top-screen sprites' unless scene.instance_variable_get(:@sprites).values.all?(&:visible);checks+=1
raise 'Native character focus was not published' unless PFDNative.packets.any? { |p| p[2]=='name' && p[10]=='A' };checks+=1
raise 'Naming did not retire its final context' unless PFDNative.packets.last[2]=='idle';checks+=1
scene=make.call('',1,1)
Input.sequence=[[Input::USE],[Input::USE]]
queue.clear
raise 'Native physical naming loop was replaced or lost cursor confirmation' unless scene.pbEntry=='A';checks+=1
scene=make.call('',1,2)
Input.sequence=[[Input::USE],[],[Input::ACTION],[Input::USE]]
queue.replace([[['char','b']],[],[],[]])
raise 'One touch plus simultaneous physical USE typed twice' unless scene.pbEntry=='b';checks+=1
scene=make.call('',0,3);queue.replace([[['cancel','']]])
raise 'Game-permitted cancel failed' unless scene.pbEntry=='';checks+=1
puts "#{edition}: #{checks} real naming-loop coexistence assertions passed"
