# Execute the actual patched game color helpers, skin assignment and color setters.
# Only the RGSS bitmap/window backend is a fixture; input and update methods are untouched.
require 'ostruct'
patched,reference,skins,edition=ARGV
class Color
  attr_accessor :red,:green,:blue,:alpha
  def initialize(r,g,b,a=255);@red=r;@green=g;@blue=b;@alpha=a;end
  def rgba;[red,green,blue,alpha];end
end
class Rect
  attr_accessor :x,:y,:width,:height
  def initialize(x=0,y=0,w=0,h=0);@x=x;@y=y;@width=w;@height=h;end
end
class Bitmap
  attr_reader :width,:height,:pixels
  def initialize(w,h);@width=w;@height=h;@pixels=Array.new(w*h){Color.new(0,0,0,0)};end
  def self.fixture(path)
    w,h,*pixels=File.binread(path).unpack('N*');image=new(w,h)
    pixels.each_with_index{|v,i|image.pixels[i]=Color.new((v>>16)&255,(v>>8)&255,v&255,(v>>24)&255)}
    image
  end
  def rect;Rect.new(0,0,width,height);end
  def get_pixel(x,y);raise 'Pixel out of bounds' unless x>=0&&x<width&&y>=0&&y<height;pixels[y*width+x];end
  def blt(x,y,source,area)
    area.height.times{|dy|area.width.times{|dx|pixels[(y+dy)*width+x+dx]=Color.new(*source.get_pixel(area.x+dx,area.y+dy).rgba)}}
  end
  def fill_rect(*args)
    area,color=args.length==2 ? args : [Rect.new(*args[0,4]),args[4]]
    area.height.times{|y|area.width.times{|x|pixels[(area.y+y)*width+area.x+x]=Color.new(*color.rgba)}}
  end
  def clear_rect(*args);fill_rect(*args,Color.new(0,0,0,0));end
  def disposed?;!!@disposed;end
  def dispose;raise 'Double disposal' if disposed?;@disposed=true;end
end
class Window;end
$PokemonTemp=OpenStruct.new(speechbubble_bubble:0)
load File.join(reference,edition,'010_DrawText.rb')
load File.join(patched,edition,'002_MessageConfig.rb')
load File.join(patched,edition,'004_SpriteWindow.rb')
load File.join(patched,edition,'005_SpriteWindow_text.rb')
# Engine-owned sprites are not allocated by this host test.
class SpriteWindow
  def dispose;@native_disposed=true;end
end
class ReadabilityDialog < Window_AdvancedTextPokemon
  attr_accessor :windowskin,:skinformat,:contents
  def refresh;@refreshed=true;end
end
class ReadabilityCommands < Window_CommandPokemon
  attr_accessor :windowskin,:skinformat,:contents
  def refresh;@refreshed=true;end
end
[ReadabilityDialog,ReadabilityCommands].each do |klass|
  klass.class_eval do
    def windowskin=(value)
      raise 'Old skin was disposed before native size/trim comparison' if @windowskin && @windowskin.disposed?
      @windowskin=value
    end
  end
end
checks=0
assert=lambda{|condition,message|raise message unless condition;checks+=1}
rgb=lambda{|color|[color.red,color.green,color.blue]}
cases=Dir[File.join(skins,edition,'*.rgba')].sort.map{|path|[File.basename(path),Bitmap.fixture(path)]}
# VX's palette can select black text on a black body. Include that format too.
vx=Bitmap.new(128,128);vx.fill_rect(vx.rect,Color.new(30,32,45));cases<<['VX',vx]
cases.each do |name,original|
  original_bytes=original.pixels.map(&:rgba)
  [ReadabilityDialog,ReadabilityCommands].each do |klass|
    window=klass.allocate
    window.__setWindowskin(original) # Original game method containing the guarded insertion.
    copy=window.windowskin;area=PFDReadability0313.body(copy)
    assert.call(copy!=original,"#{name}: native text window kept its dark source")
    area.height.times do |y|;area.width.times do |x|
      assert.call(copy.get_pixel(area.x+x,area.y+y).rgba==[255,242,217,255],"#{name}: body is not opaque paper")
    end;end
    assert.call(original.pixels.map(&:rgba)==original_bytes,"#{name}: original game skin was modified")
    assert.call(copy.get_pixel(copy.width-1,0).rgba==original.get_pixel(original.width-1,0).rgba,"#{name}: border was overwritten")
    [0,1].each do |bubble|
      $PokemonTemp.speechbubble_bubble=bubble
      base,_shadow=getDefaultTextColors(copy)
      assert.call(PFDReadability0313.contrast(rgb.call(base),PFDReadability0313::PAPER)>=4.5,"#{name}: default text lacks contrast")
      [true,false].each do |dark|
        13.times do |color|
          tag=getSkinColor(copy,color,dark);hex=tag[/<c3=([^,]+),/,1];base=rgbToColor(hex)
          assert.call(PFDReadability0313.contrast(rgb.call(base),PFDReadability0313::PAPER)>=4.5,"#{name}: formatted color #{color} lacks contrast")
        end
      end
    end
    window.baseColor=Color.new(248,248,248)
    assert.call(PFDReadability0313.contrast(rgb.call(window.baseColor),PFDReadability0313::PAPER)>=4.5,"#{name}: explicit white setter bypassed readability")
    window.__setWindowskin(original)
    assert.call(copy.disposed?,"#{name}: old window-owned copy leaked on a skin change")
    replacement=window.windowskin
    sys=Object.new;def sys.dispose;end;window.instance_variable_set(:@sysframe,sys)
    [:@selarrow,:@uparrow,:@downarrow].each{|name|window.instance_variable_set(name,sys)}
    window.dispose
    assert.call(replacement.disposed?,"#{name}: window disposal leaked its skin")
    assert.call(!original.disposed?,"#{name}: disposing a window destroyed the cached original")
  end
end
plain=SpriteWindow_Base.allocate;original=cases.first[1]
assert.call(PFDReadability0313.skin_for(plain,original).equal?(original),'Non-text artwork was changed')
assert.call(PFDReadability0313.skin_for(ReadabilityDialog.allocate,nil).nil?,'Explicitly frameless windows were replaced')
assert.call(SpriteWindow_Base.instance_method(:update).owner==SpriteWindow_Base,'Readability replaced the native update owner')
assert.call(PFDReadability0313.readable_color(cases.last[1],Color.new(0,0,0,0)).alpha==0,'Invisible text lost its alpha')
puts "#{edition}: #{checks} native window pixels/color tags/setter/lifetime assertions passed"
