# Only routes the bottom Continue / Game options pages to the native load panels.
# Panel bitmaps, colors, fonts, saved trainer/party and background stay game-owned.
module PFDLoadUi044
  module Scene
    def pbStartScene(*args)
      super
      @sprites['cmdwindow'].instance_variable_set(:@pfd_load_scene,self)
      pfd_load_layout(0)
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
if defined?(PokemonLoad_Scene)
  PokemonLoad_Scene.prepend(PFDLoadUi044::Scene) unless PokemonLoad_Scene.ancestors.include?(PFDLoadUi044::Scene)
end
