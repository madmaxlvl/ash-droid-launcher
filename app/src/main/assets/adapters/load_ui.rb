# Only routes the bottom Continue / Game options pages to the native load panels.
# Panel bitmaps, colors, fonts, saved trainer/party and background stay game-owned.
module PFDLoadUi046
  # Raster arrows avoid font-dependent glyphs and instructional text plates.
  def self.arrow(bitmap,cx,up)
    9.times do |row|
      y=up ? 5+row : 22-row
      bitmap.fill_rect(cx-row,y,row*2+1,1,Color.new(23,43,73))
      bitmap.fill_rect(cx-row+2,y,[row*2-3,1].max,1,Color.new(255,207,35)) if row>1 && row<7
    end
  end
  module Scene
    def pbStartScene(*args)
      super
      @sprites['cmdwindow'].instance_variable_set(:@pfd_load_scene,self)
      @sprites['pfd-load-hint']=Sprite.new(@viewport)
      hint=@sprites['pfd-load-hint'];hint.bitmap=Bitmap.new(64,28)
      hint.x=(Graphics.width-64)/2;hint.y=Graphics.height-32;hint.z=100000
      pfd_load_layout(0)
    end
    def pbEndScene
      hint=@sprites && @sprites['pfd-load-hint'];owned=hint && hint.bitmap
      super
    ensure
      owned.dispose if owned && !owned.disposed?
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
      options=index>0;rows=[[(Graphics.height-68)/48,1].max,6].min;first=options ? [1,index-rows+1].max : 0
      @commands.length.times do |i|
        panel=@sprites["panel#{i}"];next unless panel
        panel.visible=options ? i>=first && i<first+rows : i==0
        panel.y=options ? 32+(i-first)*48 : 32
      end
      hint=@sprites['pfd-load-hint']
      if hint
        total=@commands.length-1;last=[first+rows-1,@commands.length-1].min
        directions=[options,options ? last<total : total>0]
        if @pfd_hint_directions!=directions
          @pfd_hint_directions=directions;hint.bitmap.clear
          both=directions.all?
          PFDLoadUi046.arrow(hint.bitmap,both ? 18 : 32,true) if directions[0]
          PFDLoadUi046.arrow(hint.bitmap,both ? 46 : 32,false) if directions[1]
        end
        hint.visible=total>0
      end
      @sprites.each do |key,sprite|
        sprite.visible=!options if key=='player' || key.start_with?('party')
      end
    end
  end
end
if defined?(PokemonLoad_Scene)
  PokemonLoad_Scene.prepend(PFDLoadUi046::Scene) unless PokemonLoad_Scene.ancestors.include?(PFDLoadUi046::Scene)
end
