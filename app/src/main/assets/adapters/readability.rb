# Opaque text-window bodies. The original skin, borders, cursors and game fonts
# are preserved; only a window-owned copy is changed and freed on disposal.
module PFDReadability0313
  PAPER = [245, 250, 255]
  INK = [41, 45, 50]
  PAD_X = 6
  PAD_Y = 4
  def self.framed_text?(window)
    text_window?(window) && window.windowskin && !window.windowskin.disposed?
  end
  # Dialogue uses the game's own two-line layout. Keep menu insets separate;
  # instant text can change letterbyletter without changing a window's role.
  def self.padded_text?(window)
    framed_text?(window) && !window.instance_variable_get(:@pfd_dialogue_window)
  end
  def self.padding_x(window);padded_text?(window) ? PAD_X : 0;end
  def self.padding_y(window)
    padded_text?(window) && !window.instance_variable_get(:@pfd_fixed_readable_size) ? PAD_Y : 0
  end
  def self.clean_font(bitmap)
    return unless bitmap && !bitmap.disposed? && bitmap.font
    bitmap.font.outline=false if bitmap.font.respond_to?(:outline=)
    bitmap.font.shadow=false if bitmap.font.respond_to?(:shadow=)
  end
  module Insets
    def borderX;super+PFDReadability0313.padding_x(self)*2;end
    def borderY;super+PFDReadability0313.padding_y(self)*2;end
    def startX;super+PFDReadability0313.padding_x(self);end
    def startY;super+PFDReadability0313.padding_y(self);end
  end
  def self.body(skin)
    return nil if !skin || skin.disposed?
    w=skin.width;h=skin.height
    return Rect.new(0,0,128,128) if w==192 && h==128
    return Rect.new(0,0,64,64) if w==128 && h==128
    return Rect.new(32,16,16,16) if (w==80 || w==96) && h==48
    return Rect.new(32,32,16,16) if w==80 && h==80
    return Rect.new((w-16)/2,(h-16)/2,16,16) if w>=16 && h>=16
    nil
  end
  def self.text_window?(window)
    [:Window_UnformattedTextPokemon,:Window_AdvancedTextPokemon,
     :Window_InputNumberPokemon,:Window_DrawableCommand].any? do |name|
      Object.const_defined?(name) && window.is_a?(Object.const_get(name))
    end
  end
  def self.skin_for(window,skin)
    area=body(skin)
    return skin unless area && text_window?(window)
    copy=Bitmap.new(skin.width,skin.height)
    copy.blt(0,0,skin,skin.rect)
    copy.fill_rect(area,Color.new(*PAPER))
    copy.instance_variable_set(:@pfd_readable_body,true)
    # VX adds a patterned layer to its base. Clear that overlay, retain trim.
    copy.clear_rect(0,64,64,64) if skin.width==128 && skin.height==128
    copy.fill_rect(64,96,8,8,Color.new(*INK)) if skin.width==128 && skin.height==128
    old=window.instance_variable_get(:@pfd_readable_skin)
    window.instance_variable_set(:@pfd_readable_skin,copy)
    window.instance_variable_set(:@pfd_previous_skin,old)
    copy
  rescue StandardError
    copy.dispose if copy && !copy.disposed?
    skin
  end
  def self.assigned(window)
    old=window.instance_variable_get(:@pfd_previous_skin)
    old.dispose if old && !old.disposed?
    window.instance_variable_set(:@pfd_previous_skin,nil)
  end
  def self.release(window)
    assigned(window)
    skin=window.instance_variable_get(:@pfd_readable_skin)
    skin.dispose if skin && !skin.disposed?
    window.instance_variable_set(:@pfd_readable_skin,nil)
  end
  def self.background(skin)
    area=body(skin)
    return nil unless area
    sums=[0.0,0.0,0.0];count=0
    4.times do |y|;4.times do |x|
      pixel=skin.get_pixel((area.x+(x+0.5)*area.width/4).to_i,(area.y+(y+0.5)*area.height/4).to_i)
      next if pixel.alpha==0
      sums[0]+=pixel.red;sums[1]+=pixel.green;sums[2]+=pixel.blue;count+=1
    end;end
    count>0 ? sums.map{|value|value/count} : nil
  end
  def self.luminance(rgb)
    linear=rgb.map{|value|v=value/255.0;v<=0.04045 ? v/12.92 : ((v+0.055)/1.055)**2.4}
    linear[0]*0.2126+linear[1]*0.7152+linear[2]*0.0722
  end
  def self.contrast(a,b)
    light,dark=[luminance(a),luminance(b)].sort.reverse
    (light+0.05)/(dark+0.05)
  end
  def self.readable_color(skin,color)
    bg=background(skin)
    return color unless bg && color && color.alpha>0
    rgb=[color.red,color.green,color.blue]
    return color if contrast(rgb,bg)>=4.5
    target=contrast([0,0,0],bg)>contrast([255,255,255],bg) ? 0 : 255
    1.upto(10) do |step|
      adjusted=rgb.map{|v|(v+(target-v)*step/10.0).round}
      return Color.new(*adjusted,color.alpha) if contrast(adjusted,bg)>=4.5
    end
    color
  end
  def self.colors(skin,pair)
    base=readable_color(skin,pair[0])
    # Opaque reading windows need crisp glyphs, not three extra shadow copies.
    return [base,Color.new(0,0,0,0)] if skin && skin.instance_variable_get(:@pfd_readable_body)
    return pair if base.equal?(pair[0])
    [base,luminance(background(skin))>0.4 ? Color.new(229,218,197) : Color.new(24,28,35)]
  end
  def self.tag(skin,value)
    match=value.match(/\A<c3=([0-9A-Fa-f]{6,8}),([0-9A-Fa-f]{6,8})>\z/)
    return value unless match
    original=rgbToColor(match[1]);base=readable_color(skin,original)
    if skin && skin.instance_variable_get(:@pfd_readable_body)
      return shadowc3tag(base,Color.new(0,0,0,0))
    end
    return value if base.equal?(original)
    shadow=luminance(background(skin))>0.4 ? Color.new(229,218,197) : Color.new(24,28,35)
    shadowc3tag(base,shadow)
  end
end

def getDefaultTextColors(windowskin)
  PFDReadability0313.colors(windowskin,pfd_default_text_colors_0313(windowskin))
end
def getSkinColor(windowskin,color,isDarkSkin)
  PFDReadability0313.tag(windowskin,pfd_skin_color_0313(windowskin,color,isDarkSkin))
end
