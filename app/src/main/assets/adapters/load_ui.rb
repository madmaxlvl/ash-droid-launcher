# Load-screen presentation only. The game's saved trainer/party, commands and input stay native.
module PFDLoadUi041
  PAPER = [245,250,255].freeze
  INK = [23,43,73].freeze
  RED = [219,62,89].freeze
  GOLD = [255,214,90].freeze
  def self.color(rgb); Color.new(*rgb); end
  def self.round(bitmap,x,y,w,h,r,rgb)
    h.to_i.times do |dy|
      distance = dy < r ? r-dy-0.5 : dy >= h-r ? dy-(h-r)+0.5 : 0
      inset = distance > 0 ? (r-Math.sqrt([0,r*r-distance*distance].max)).ceil : 0
      bitmap.fill_rect(x+inset,y+dy,w-inset*2,1,color(rgb)) if w > inset*2
    end
  end
  def self.disc(bitmap,x,y,r,rgb)
    (-r.to_i..r.to_i).each do |dy|
      half=Math.sqrt([0,r*r-dy*dy].max).to_i
      bitmap.fill_rect(x-half,y+dy,half*2+1,1,color(rgb))
    end
  end
  def self.card(bitmap,y,w,h,selected,continued)
    round(bitmap,2,y+2,w-4,h-4,18,selected ? RED : INK)
    round(bitmap,5,y+5,w-10,h-10,15,selected ? GOLD : [255,255,255])
    round(bitmap,8,y+8,w-16,h-16,12,continued ? [210,240,227] : [221,237,251])
    # A quiet Poké Ball watermark stays behind the game's own labels and party art.
    x=w-34;cy=y+h/2;r=[h/2-13,16].min
    disc(bitmap,x,cy,r,[188,210,230]);disc(bitmap,x,cy,r-3,PAPER)
    bitmap.fill_rect(x-r+3,cy-2,(r-3)*2+1,4,color([188,210,230]))
    disc(bitmap,x,cy,5,[188,210,230]);disc(bitmap,x,cy,2,PAPER)
  end
  class Sheet
    attr_reader :bitmap
    def initialize(width)
      @bitmap=Bitmap.new(width,536)
      PFDLoadUi041.card(@bitmap,0,width,222,false,true)
      PFDLoadUi041.card(@bitmap,222,width,222,true,true)
      PFDLoadUi041.card(@bitmap,444,width,46,false,false)
      PFDLoadUi041.card(@bitmap,490,width,46,true,false)
    end
    def width;@bitmap.width;end
    def dispose;@bitmap.dispose unless @bitmap.disposed?;end
  end
  module Panel
    def initialize(*args)
      super
      old=@bgbitmap;replacement=nil
      begin
        replacement=PFDLoadUi041::Sheet.new(old.width)
        @bgbitmap=replacement;@pfd_load_palette=true;@refreshBitmap=true;refresh
        old.dispose
      rescue StandardError => error
        @bgbitmap=old;@pfd_load_palette=false;replacement.dispose if replacement
        @refreshBitmap=true;refresh
        PFDScene.warn_once('load panel presentation',error) if defined?(PFDScene)
      end
    end
    def pbDrawTextPositions(bitmap,positions,*args)
      if @pfd_load_palette
        positions=positions.map do |original|
          row=original.dup
          rgb=row[4].equal?(PokemonLoadPanel::MALETEXTCOLOR) ? [40,98,198] :
              row[4].equal?(PokemonLoadPanel::FEMALETEXTCOLOR) ? RED : INK
          row[4]=PFDLoadUi041.color(rgb);row[5]=PFDLoadUi041.color([219,231,243]);row
        end
      end
      super(bitmap,positions,*args)
    end
  end
  module Scene
    def pbStartScene(*args)
      super
      begin
        backdrop=PFDLoadUi041::Backdrop.new(@viewport)
        @sprites['background'].visible=false if @sprites['background']
        @sprites['pfd-load-background']=backdrop
      rescue StandardError => error
        PFDScene.warn_once('load background presentation',error) if defined?(PFDScene)
      end
    end
  end
end

if defined?(PokemonLoadPanel) && defined?(PokemonLoad_Scene) && defined?(Sprite)
  module PFDLoadUi041
    class Backdrop < Sprite
      def initialize(viewport)
        super(viewport)
        self.bitmap=Bitmap.new(Graphics.width,Graphics.height);self.z=-1
        bitmap.fill_rect(0,0,bitmap.width,bitmap.height,PFDLoadUi041.color([225,239,255]))
        x=(bitmap.width*0.91).to_i;y=(bitmap.height*0.86).to_i;r=(bitmap.height*0.47).to_i
        PFDLoadUi041.disc(bitmap,x,y,r,[206,227,248])
        PFDLoadUi041.disc(bitmap,x,y,r-3,[235,246,255])
        PFDLoadUi041.disc(bitmap,x,y,r*0.65,[215,233,249])
        PFDLoadUi041.disc(bitmap,x,y,r*0.65-3,[235,246,255])
        bitmap.fill_rect(6,12,5,[bitmap.height/4,80].min,PFDLoadUi041.color(PFDLoadUi041::RED))
        bitmap.fill_rect(bitmap.width-11,bitmap.height-[bitmap.height/4,80].min-12,5,[bitmap.height/4,80].min,PFDLoadUi041.color([53,184,208]))
      end
      def dispose
        bitmap.dispose if bitmap && !bitmap.disposed?
        super
      end
    end
  end
  PokemonLoadPanel.prepend(PFDLoadUi041::Panel) unless PokemonLoadPanel.ancestors.include?(PFDLoadUi041::Panel)
  PokemonLoad_Scene.prepend(PFDLoadUi041::Scene) unless PokemonLoad_Scene.ancestors.include?(PFDLoadUi041::Scene)
end
