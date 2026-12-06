# Only routes the bottom Continue / Game options pages to the native load panels.
# Panel bitmaps, colors, fonts, saved trainer/party and background stay game-owned.
module PFDLoadUi045
  module Scene
    def pbStartScene(*args)
      super
      @sprites['cmdwindow'].instance_variable_set(:@pfd_load_scene,self)
      @sprites['pfd-load-hint']=Sprite.new(@viewport)
      hint=@sprites['pfd-load-hint'];hint.bitmap=Bitmap.new([Graphics.width-32,1].max,28)
      hint.x=16;hint.y=Graphics.height-32;hint.z=100000
      pbSetSmallFont(hint.bitmap)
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
        label=options ? (last<total ? _INTL("Options {1}-{2} of {3} - DOWN for more",first,last,total) :
            _INTL("Options {1}-{2} of {3} - UP / BACK",first,last,total)) : _INTL("More game options - press DOWN / START")
        if @pfd_hint_label!=label
          @pfd_hint_label=label;hint.bitmap.clear
          hint.bitmap.fill_rect(0,0,hint.bitmap.width,hint.bitmap.height,Color.new(245,250,255))
          hint.bitmap.font.color=Color.new(23,43,73)
          hint.bitmap.draw_text(6,0,hint.bitmap.width-12,28,label,1)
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
  PokemonLoad_Scene.prepend(PFDLoadUi045::Scene) unless PokemonLoad_Scene.ancestors.include?(PFDLoadUi045::Scene)
end
