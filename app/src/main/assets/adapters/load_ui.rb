# Only routes the bottom Continue / Game options pages to the native load panels.
# Panel bitmaps, colors, fonts, saved trainer/party and background stay game-owned.
module PFDLoadUi047
  # Raster arrows avoid font-dependent glyphs and instructional text plates.
  def self.arrow(bitmap,cx,up)
    gold=Color.new(255,215,40)
    2.times do |chevron|
      (-18..18).each do |x|
        depth=((18-x.abs)*0.65).to_i
        y=(up ? 26-depth : 12+depth)+chevron*13
        bitmap.fill_rect(cx+x-1,y,3,5,gold)
      end
    end
  end
  module Scene
    def pbStartScene(*args)
      super
      @sprites['cmdwindow'].instance_variable_set(:@pfd_load_scene,self)
      @sprites['pfd-load-hint']=Sprite.new(@viewport)
      hint=@sprites['pfd-load-hint'];hint.bitmap=Bitmap.new(160,56)
      hint.x=(Graphics.width-160)/2;hint.y=Graphics.height-64;hint.z=100000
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
          if directions.any?
            hint.bitmap.fill_rect(2,4,156,48,Color.new(23,43,73))
            hint.bitmap.fill_rect(4,6,152,44,Color.new(255,255,255))
            hint.bitmap.fill_rect(7,9,146,38,Color.new(23,43,73))
          end
          both=directions.all?
          PFDLoadUi047.arrow(hint.bitmap,both ? 40 : 80,true) if directions[0]
          PFDLoadUi047.arrow(hint.bitmap,both ? 120 : 80,false) if directions[1]
        end
        hint.visible=total>0
        # The original load scene calls pbSelectPanel on every update. Move only
        # the cue sprite; cached arrow pixels and native panel positions stay fixed.
        if hint.visible
          time=(Graphics.frame_count rescue 0).to_f/[Graphics.frame_rate,1].max
          wave=Math.sin(time*Math::PI*2/1.1)
          lift=(wave+1)*2
          hint.y=Graphics.height-64+(directions[1] ? lift : 4-lift)
          hint.opacity=(246+wave*9).round
        end
      end
      @sprites.each do |key,sprite|
        sprite.visible=!options if key=='player' || key.start_with?('party')
      end
    end
  end
end
if defined?(PokemonLoad_Scene)
  PokemonLoad_Scene.prepend(PFDLoadUi047::Scene) unless PokemonLoad_Scene.ancestors.include?(PFDLoadUi047::Scene)
end
