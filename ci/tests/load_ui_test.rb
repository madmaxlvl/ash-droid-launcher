# Execute the patched official Continue panels/scene using a bounded RGSS fixture.
require 'ostruct'
patched,edition=ARGV
class Color
  attr_accessor :red,:green,:blue,:alpha
  def initialize(r,g,b,a=255);@red=r;@green=g;@blue=b;@alpha=a;end
  def rgba;[red,green,blue,alpha];end
end
class Rect
  attr_accessor :x,:y,:width,:height
  def initialize(x,y,w,h);@x=x;@y=y;@width=w;@height=h;end
end
class Bitmap
  attr_reader :width,:height,:pixels
  attr_accessor :texts
  def font;@font||=OpenStruct.new(color:nil);end
  def draw_text(*args);@texts<<args;end
  def initialize(w,h);@width=w;@height=h;@pixels=Array.new(w*h){[0,0,0,0]};@texts=[];end
  def clear;@pixels.fill([0,0,0,0]);end
  def fill_rect(x,y,w,h,color)
    [0,y.to_i].max.upto([height-1,(y+h-1).to_i].min) do |py|
      left=[0,x.to_i].max;right=[width,(x+w).to_i].min
      @pixels[py*width+left,right-left]=Array.new(right-left){color.rgba} if right>left
    end
  end
  def blt(x,y,source,rect)
    rect.height.times do |dy|
      @pixels[(y+dy)*width+x,rect.width]=source.pixels[(rect.y+dy)*source.width+rect.x,rect.width].map(&:dup)
    end
  end
  def disposed?;!!@disposed;end
  def dispose;raise 'Double bitmap disposal' if disposed?;@disposed=true;end
end
BitmapWrapper=Bitmap
class Sprite
  attr_accessor :bitmap,:x,:y,:z,:visible,:viewport,:opacity
  def initialize(viewport=nil);@viewport=viewport;@visible=true;@z=0;end
  def disposed?;!!@disposed;end
  def dispose;@disposed=true;end
end
SpriteWrapper=Sprite
class AnimatedBitmap
  attr_reader :bitmap
  def initialize(path);@bitmap=Bitmap.new(432,536);@bitmap.fill_rect(0,0,432,536,Color.new(8,12,20));@bitmap.fill_rect(0,222,432,222,Color.new(35,52,83));end
  def width;bitmap.width;end
  def dispose;bitmap.dispose;end
end
class Viewport
  attr_accessor :z
  def initialize(*args);end
  def dispose;end
end
class Window_CommandPokemon < Sprite
  attr_accessor :index,:commands
  def initialize(commands);super();@commands=commands;@index=0;end
end
module Graphics
  class << self;attr_accessor :frame_count;end
  self.frame_count=0
  def self.width;512;end
  def self.height;384;end
  def self.frame_rate;60;end
end
def _INTL(text,*values);values.each_with_index{|v,i|text=text.gsub("{#{i+1}}",v.to_s)};text;end
def pbSetSystemFont(bitmap);end
def pbSetSmallFont(bitmap);end
def pbDrawTextPositions(bitmap,texts);bitmap.texts=texts;end
def getDisplayDifficultyFromIndex(index);'Normal';end
def getGameModeFromIndex(index);'Classic';end
def pbGetMapNameFromId(index);'Pallet Town';end
def addBackgroundOrColoredPlane(hash,key,*args);hash[key]=Sprite.new;end
def pbFadeOutAndHide(sprites);end
def pbDisposeSpriteHash(sprites);sprites.each_value(&:dispose);end
def pbUpdateSpriteHash(sprites);end
load File.join(patched,edition,'013_UI_Load.rb')
checks=0
check=lambda{|v,message|raise message unless v;checks+=1}
trainer=OpenStruct.new(name:'Max',badge_count:3,lowest_difficulty:1,game_mode:0)
def trainer.male?;true;end
def trainer.female?;false;end
panel=PokemonLoadPanel.new(0,'Continue',true,trainer,60*3600,1)
check.call(panel.instance_variable_get(:@trainer).equal?(trainer),'Replaced the saved trainer')
check.call(panel.bitmap.texts.any?{|t|t[0]=='Max'},'Lost the native trainer label')
check.call(panel.bitmap.texts.any?{|t|t[0]=='3'},'Lost the native badge count')
check.call(panel.bitmap.texts.any?{|t|t[0]=='1h 0m'},'Lost native play time')
check.call(panel.bitmap.texts.any?{|t|t[0]=='Pallet Town'},'Lost native map label')
check.call(panel.bitmap.texts.first[4].equal?(PokemonLoadPanel::TEXTCOLOR),'Replaced native panel text color')
check.call(PokemonLoadPanel::TEXTCOLOR.rgba==[232,232,232,255],'Changed game-global text colors')
selected=panel.bitmap.pixels[5*432+216]
panel.selected=false
check.call(panel.bitmap.pixels[5*432+216]!=selected,'Native selection did not use the original selected art')
owned=panel.instance_variable_get(:@bgbitmap).bitmap;front=panel.bitmap;panel.dispose
check.call(owned.disposed?&&front.disposed?,'Panel-owned bitmap leaked')
scene=PokemonLoad_Scene.new;scene.pbStartScene(['Continue','New Game','System Options'],true,trainer,216000,1)
sprites=scene.instance_variable_get(:@sprites)
check.call(sprites['background'].visible,'Native title background was hidden')
check.call(!sprites.key?('pfd-load-background'),'Injected a replacement title background')
check.call(sprites['panel0'].instance_variable_get(:@bgbitmap).is_a?(AnimatedBitmap),'Replaced the original loadPanels asset')
check.call(PokemonLoad_Scene.instance_method(:pbSetParty).owner==PokemonLoad_Scene,'Replaced native party layout')
check.call(sprites['cmdwindow'].index==0,'Changed native starting command')
check.call(sprites['panel0'].visible&&!sprites['panel1'].visible&&!sprites['panel2'].visible,'Continue page contains secondary commands')
scene.pfd_load_options(sprites['cmdwindow'],true)
check.call(sprites['cmdwindow'].index==1&&!sprites['panel0'].visible&&sprites['panel1'].visible,'Game options did not use the native first secondary command')
check.call(sprites['panel1'].y==32,'Game options did not move into the visible viewport')
scene.pfd_load_options(sprites['cmdwindow'],false)
check.call(sprites['cmdwindow'].index==0&&sprites['panel0'].visible&&!sprites['panel1'].visible,'Returning from options did not restore Continue')
scene.pbSelectPanel(0,1)
check.call(!sprites['panel0'].selected&&sprites['panel1'].selected,'Native panel navigation changed')
check.call(!sprites['panel0'].visible&&sprites['panel1'].visible,'Physical selection did not reveal its native options page')
hint=sprites['pfd-load-hint'];hint_bitmap=hint.bitmap
check.call(hint.visible && scene.instance_variable_get(:@pfd_hint_directions)==[true,false],'Missing native up arrow at end of options')
check.call(hint_bitmap.texts.empty?,'Native arrow cue still draws instructional text')
check.call(hint_bitmap.pixels.any?{|pixel|pixel[3]>0},'Native up arrow has no visible pixels')
check.call(hint_bitmap.pixels.first[3]==0,'Native arrow cue added an opaque text plate')
scene.pfd_load_options(sprites['cmdwindow'],false)
check.call(hint.visible && scene.instance_variable_get(:@pfd_hint_directions)==[false,true],'Missing native title down arrow')
gold=[255,215,40,255]
check.call(hint_bitmap.pixels[37*160+80]==gold && hint_bitmap.pixels[14*160+80]!=gold,'Title double chevrons do not point down')
check.call(hint_bitmap.width>=160 && hint_bitmap.height>=56,'Native title arrows are still too small')
check.call(hint_bitmap.pixels.count{|pixel|pixel==gold}>250,'Native double chevrons lack a substantial visible area')
check.call(hint_bitmap.pixels[20*160+8]==[23,43,73,255],'Native arrows lack their contrasting dark badge')
before=[hint.y,hint.opacity];panel_y=sprites['panel0'].y;pixels=hint_bitmap.pixels.map(&:dup)
Graphics.frame_count=16;scene.pbUpdate
check.call([hint.y,hint.opacity]!=before,'Original native scene update did not animate title arrows')
check.call(sprites['panel0'].y==panel_y && sprites['cmdwindow'].index==0,'Decorative native animation moved or selected a game option')
check.call(hint_bitmap.pixels==pixels,'Native arrow animation repainted its cached bitmap')
[0,16,33,49,66].each do |frame|
  Graphics.frame_count=frame;scene.pbUpdate
  check.call(hint.y>=Graphics.height-64 && hint.y+hint_bitmap.height<=Graphics.height,'Animated native arrows escaped their footer')
end
check.call(hint.y+hint_bitmap.height<=Graphics.height,'Native overflow cue escaped viewport')
many=PokemonLoad_Scene.new;many.pbStartScene(['Continue']+(1..9).map{|i|"Option #{i}"},true,trainer,216000,1)
many_sprites=many.instance_variable_get(:@sprites);many.pfd_load_options(many_sprites['cmdwindow'],true)
check.call(many.instance_variable_get(:@pfd_hint_directions)==[true,true],'Long native title list needs both arrows')
many_bitmap=many_sprites['pfd-load-hint'].bitmap
check.call(many_bitmap.pixels[16*160+40]==gold && many_bitmap.pixels[37*160+120]==gold,'Long native list did not draw both double arrows')
many.pbSelectPanel(1,9)
check.call(many_sprites['panel9'].visible,'Last native option is unreachable')
check.call(many.instance_variable_get(:@pfd_hint_directions)==[true,false],'End of native list needs only the up arrow')
check.call(many_bitmap.texts.empty?,'Options overflow still draws instructions')
many.pbEndScene
single=PokemonLoad_Scene.new;single.pbStartScene(['New Game'],false,nil,0,1)
check.call(!single.instance_variable_get(:@sprites)['pfd-load-hint'].visible,'Single-choice title shows fake overflow')
check.call(single.instance_variable_get(:@sprites)['pfd-load-hint'].bitmap.pixels.none?{|pixel|pixel[3]>0},'Single-choice title still paints an arrow')
single.pbEndScene
scene.pbEndScene
check.call(hint_bitmap.disposed?,'Native overflow cue bitmap leaked')
check.call(sprites.values.all?(&:disposed?),'Native scene sprites leaked')
puts "#{edition}: #{checks} native Continue original-art/data/selection/lifetime checks passed"
