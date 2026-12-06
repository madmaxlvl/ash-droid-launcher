# Load-screen presentation only. The game's saved trainer/party, commands and input stay native.
module PFDLoadUi043
  PAPER = [245,250,255].freeze
  INK = [23,43,73].freeze
  RED = [255,82,99].freeze
  GOLD = [255,206,61].freeze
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
    # Inked sticker edge, hard cel shadow and quiet opaque paper for native text.
    round(bitmap,2,y+3,w-4,h-5,18,INK)
    round(bitmap,5,y+5,w-10,h-12,15,selected ? GOLD : [255,255,246])
    round(bitmap,9,y+9,w-18,h-21,11,continued ? [216,248,232] : [225,245,255])
    bitmap.fill_rect(14,y+h-16,w-28,4,color(continued ? [80,214,169] : [69,205,235]))
    bitmap.fill_rect(13,y+16,3,[h-40,24].min,color(selected ? RED : [69,205,235]))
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
      PFDLoadUi043.card(@bitmap,0,width,222,false,true)
      PFDLoadUi043.card(@bitmap,222,width,222,true,true)
      PFDLoadUi043.card(@bitmap,444,width,46,false,false)
      PFDLoadUi043.card(@bitmap,490,width,46,true,false)
    end
    def width;@bitmap.width;end
    def dispose;@bitmap.dispose unless @bitmap.disposed?;end
  end
  module Panel
    def initialize(*args)
      super
      old=@bgbitmap;replacement=nil
      begin
        replacement=PFDLoadUi043::Sheet.new(old.width)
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
          row[4]=PFDLoadUi043.color(rgb);row[5]=PFDLoadUi043.color([219,231,243]);row
        end
      end
      super(bitmap,positions,*args)
    end
  end
  module Scene
    def pbStartScene(*args)
      super
      begin
        backdrop=PFDLoadUi043::Backdrop.new(@viewport)
        @sprites['background'].visible=false if @sprites['background']
        @sprites['pfd-load-background']=backdrop
        @sprites['cmdwindow'].instance_variable_set(:@pfd_load_scene,self)
        pfd_load_layout(0)
      rescue StandardError => error
        PFDScene.warn_once('load background presentation',error) if defined?(PFDScene)
      end
    end
    def pfd_load_options(window,options)
      return if options && @commands.length<2
      old=window.index;window.index=options ? [1,window.index].max : 0
      pbSelectPanel(old,window.index);pfd_load_layout(window.index)
    end
    def pbSelectPanel(old,new_index)
      super
      pfd_load_layout(new_index)
    end
    def pfd_load_layout(index)
      options=index>0;first=options ? [1,index-5].max : 0
      @commands.length.times do |i|
        panel=@sprites["panel#{i}"];next unless panel
        panel.visible=options ? i>=first && i<first+6 : i==0
        panel.y=options ? 32+(i-first)*48 : 32
      end
      @sprites.each do |key,sprite|
        sprite.visible=!options if key=='player' || key.start_with?('party')
      end
    end
  end
end

if defined?(PokemonLoadPanel) && defined?(PokemonLoad_Scene) && defined?(Sprite)
  module PFDLoadUi043
    class Backdrop < Sprite
      def initialize(viewport)
        super(viewport)
        self.bitmap=Bitmap.new(Graphics.width,Graphics.height);self.z=-1
        bitmap.fill_rect(0,0,bitmap.width,bitmap.height,PFDLoadUi043.color([220,246,252]))
        x=(bitmap.width*0.91).to_i;y=(bitmap.height*0.86).to_i;r=(bitmap.height*0.47).to_i
        PFDLoadUi043.disc(bitmap,x,y,r,[206,227,248])
        PFDLoadUi043.disc(bitmap,x,y,r-3,[235,246,255])
        PFDLoadUi043.disc(bitmap,x,y,r*0.65,[215,233,249])
        PFDLoadUi043.disc(bitmap,x,y,r*0.65-3,[235,246,255])
        # Comic halftone lives at the margins, outside the native reading panels.
        10.times do |row|
          4.times do |column|
            px=bitmap.width-39+column*10+(row%2)*3
            PFDLoadUi043.disc(bitmap,px,20+row*12,1,[125,199,219])
          end
        end
        bitmap.fill_rect(6,12,5,[bitmap.height/4,80].min,PFDLoadUi043.color(PFDLoadUi043::RED))
        bitmap.fill_rect(bitmap.width-11,bitmap.height-[bitmap.height/4,80].min-12,5,[bitmap.height/4,80].min,PFDLoadUi043.color([53,184,208]))
      end
      def dispose
        bitmap.dispose if bitmap && !bitmap.disposed?
        super
      end
    end
  end
  PokemonLoadPanel.prepend(PFDLoadUi043::Panel) unless PokemonLoadPanel.ancestors.include?(PFDLoadUi043::Panel)
  PokemonLoad_Scene.prepend(PFDLoadUi043::Scene) unless PokemonLoad_Scene.ancestors.include?(PFDLoadUi043::Scene)
end
