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
  def font;@font||=OpenStruct.new(name:nil,size:nil,outline:true,shadow:true);end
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
      assert.call(copy.get_pixel(area.x+x,area.y+y).rgba==[245,250,255,255],"#{name}: body is not opaque paper")
    end;end
    assert.call(original.pixels.map(&:rgba)==original_bytes,"#{name}: original game skin was modified")
    assert.call(copy.get_pixel(copy.width-1,0).rgba==original.get_pixel(original.width-1,0).rgba,"#{name}: border was overwritten")
    [0,1].each do |bubble|
      $PokemonTemp.speechbubble_bubble=bubble
      base,_shadow=getDefaultTextColors(copy)
      assert.call(_shadow.alpha==0,"#{name}: reading text still has layered shadow outlines")
      assert.call(PFDReadability0313.contrast(rgb.call(base),PFDReadability0313::PAPER)>=4.5,"#{name}: default text lacks contrast")
      [true,false].each do |dark|
        13.times do |color|
          tag=getSkinColor(copy,color,dark);hex=tag[/<c3=([^,]+),/,1];base=rgbToColor(hex)
          assert.call(PFDReadability0313.contrast(rgb.call(base),PFDReadability0313::PAPER)>=4.5,"#{name}: formatted color #{color} lacks contrast")
        end
      end
    end
    assert.call(window.borderX==44 && window.startX==22,"#{name}: native horizontal text padding missing") if window.skinformat==0
    assert.call(window.borderY==40 && window.startY==20,"#{name}: native vertical text padding missing") if window.skinformat==0
    window.instance_variable_set(:@pfd_fixed_readable_size,true)
    assert.call(PFDReadability0313.padding_y(window)==0,"#{name}: fixed-size native rows lost height")
    window.instance_variable_set(:@pfd_fixed_readable_size,false)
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
# Exercise the real patched font setters; engine outlines must not multiply native text passes.
def getCurrentLanguage;:ENGLISH;end
module MessageConfig
  def self.pbGetSpeechFrame;'fixture';end
  def self.pbGetSystemFontName;'Power Green';end
  def self.pbGetSmallFontName;'Power Green Small';end
  def self.pbGetNarrowFontName;'Power Green Narrow';end
end
bitmap=Bitmap.new(1,1)
[:pbSetSystemFont,:pbSetSmallFont,:pbSetNarrowFont].each do |setter|
  bitmap.font.outline=true;bitmap.font.shadow=true;send(setter,bitmap)
  assert.call(bitmap.font.outline==false && bitmap.font.shadow==false,"#{setter}: extra engine outlines remain")
end
assert.call(bitmap.font.name=='Power Green Narrow','Changed native font family')
# Automatic command sizes retain their original row count while adding margin.
module Graphics
  def self.width;512;end
  def self.height;384;end
end
window=ReadabilityCommands.allocate;window.__setWindowskin(cases.last[1])
window.instance_variable_set(:@row_height,32);window.instance_variable_set(:@column_max,1);window.instance_variable_set(:@column_spacing,0)
dims=[];window.getAutoDims(['A','B','C'],dims,200)
assert.call(dims[1]==136,'Auto-sized native command box did not grow with its padding')
window.instance_variable_set(:@height,dims[1])
assert.call(window.send(:priv_page_item_max)==3,'Auto-sized command box lost a visible row')
window.instance_variable_set(:@pfd_fixed_readable_size,true);window.instance_variable_set(:@height,128)
assert.call(window.send(:priv_page_item_max)==3,'Fixed native rectangle lost a visible row')
# Run the actual fixed-size constructor and resize method, not just a manually set flag.
$pfd_layout_skin=cases.last[1]
class NativeSizedCommands < ReadabilityCommands
  attr_accessor :x,:y,:width,:height,:viewport
  def initialize(commands,width)
    @row_height=32;@column_max=1;@column_spacing=0;@commands=commands
    __setWindowskin($pfd_layout_skin)
    dims=[];getAutoDims(commands,dims,width);@width,@height=dims
  end
end
fixed=NativeSizedCommands.newWithSize(['A','B','C'],0,0,200,128)
assert.call(fixed.instance_variable_get(:@pfd_fixed_readable_size),'Native fixed constructor did not set layout mode')
assert.call(fixed.borderY==32 && fixed.send(:priv_page_item_max)==3,'Fixed constructor clipped a native row')
fixed.resizeToFit(['A','B','C'],200)
assert.call(!fixed.instance_variable_get(:@pfd_fixed_readable_size),'Native auto-size method retained fixed layout mode')
assert.call(fixed.height==136 && fixed.send(:priv_page_item_max)==3,'Switching to auto size did not reserve text margin')
assert.call(PFDReadability0313.padding_x(plain)==0,'Non-text artwork received text insets')
# Run the actual dialogue factory and original positioning method. Marking the
# role before native sizing must restore the original two-line geometry.
load File.join(patched,edition,'011_Messages.rb')
class ReadabilityDialog
  attr_accessor :x,:y,:z,:visible,:letterbyletter,:back_opacity,:width,:height
  def initialize(*args);__setWindowskin($pfd_layout_skin);end
  def setSkin(skin);end
end
class << Window_AdvancedTextPokemon
  alias pfd_fixture_new new
  def new(*args);ReadabilityDialog.pfd_fixture_new(*args);end
end
dialogue=pbCreateMessageWindow(nil,'fixture')
assert.call(dialogue.instance_variable_get(:@pfd_dialogue_window),'Actual message factory did not mark dialogue')
assert.call(dialogue.height==96 && dialogue.width==512 && dialogue.y==288,'Dialogue gained blank space beyond the original two-line geometry')
assert.call(dialogue.borderX==32 && dialogue.borderY==32 && dialogue.startX==16 && dialogue.startY==16,'Dialogue still has extra menu insets')
[true,false].each do |instant|
  dialogue.letterbyletter=instant
  assert.call(PFDReadability0313.padding_x(dialogue)==0 && PFDReadability0313.padding_y(dialogue)==0,'Instant text changed dialogue margins')
end
status=pbCreateStatusWindow
assert.call(!status.instance_variable_get(:@pfd_dialogue_window) && status.height==104,'Dialogue exception leaked into status/menu windows')
assert.call(PFDReadability0313.padding_x(status)==6 && PFDReadability0313.padding_y(status)==4,'Status/menu text lost its readable margins')
PFDReadability0313.release(dialogue);PFDReadability0313.release(status)
class << Window_AdvancedTextPokemon;alias new pfd_fixture_new;end
# Icon-bearing native pause commands take the formatted branch. It must carry
# the window's own contrast colors and preserve transparent shadow alpha.
class ReadabilityAdvancedCommands < Window_AdvancedCommandPokemon
  attr_accessor :windowskin,:skinformat,:contents
  def refresh;end
end
def getFormattedText(bitmap,x,y,width,height,text,*args);$pfd_formatted_call=text;[];end
def drawFormattedChars(*args);end
formatted=ReadabilityAdvancedCommands.allocate;formatted.__setWindowskin($pfd_layout_skin)
formatted.contents=Bitmap.new(220,32);formatted.instance_variable_set(:@index,-1)
formatted.baseColor,formatted.shadowColor=getDefaultTextColors(formatted.windowskin)
formatted.instance_variable_set(:@commands,['<icon=menuIcons/POKEMON> Pokémon'])
formatted.drawItem(0,1,Rect.new(0,0,220,32))
prefix=$pfd_formatted_call.match(/\A<c3=([0-9A-F]+),([0-9A-F]+)>/)
assert.call(prefix && rgbToColor(prefix[2]).alpha==0,'Formatted native command lost transparent shadow alpha')
assert.call(PFDReadability0313.contrast(rgb.call(rgbToColor(prefix[1])),PFDReadability0313::PAPER)>=4.5,'Icon-bearing native option bypassed contrast color')
assert.call($pfd_formatted_call.include?('<icon=menuIcons/POKEMON> Pokémon'),'Lost native command icon or label')
puts "#{edition}: #{checks} native window pixels/color tags/setter/lifetime assertions passed"
