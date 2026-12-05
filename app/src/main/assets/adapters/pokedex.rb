# Native lists, native indices and native seen/owned restrictions on both screens.
module PFDPokedex0312
  def self.context(scene)
    ctx=scene.instance_variable_get(:@pfd_dex_context)
    if !ctx || ctx!=PFDScene.last_context
      ctx=PFDScene.context
      scene.instance_variable_set(:@pfd_dex_context,ctx)
    end
    ctx
  end
  def self.list_input(scene)
    return unless PFDScene.ready?
    list=scene.instance_variable_get(:@dexlist) || []
    window=scene.instance_variable_get(:@sprites)['pokedex']
    return unless window
    index=window.index
    first=(index/7)*7
    ctx=context(scene)
    rows=list[first,7].to_a.each_with_index.map do |row,offset|
      [first+offset,row[0],PFDScene.safe(row[1]),row[4].to_i-(row[5] ? 1 : 0),$Trainer.owned?(row[0]) ? 1 : 0,$Trainer.seen?(row[0]) ? 1 : 0].join("\t")
    end
    return unless PFDScene.publish('pokedex',ctx,index,list.length,first,scene.instance_variable_get(:@searchResults) ? 'Search results' : 'Pokédex',*rows)
    PFDScene.actions(ctx).each do |op,value|
      return :back if op=='back'
      if op=='scroll' && value.to_s.match?(/\A-?[0-9]{1,2}\z/) && !list.empty?
        step=[[value.to_i,-12].max,12].min
        window.index=[[index+step,0].max,list.length-1].min
        return
      elsif op=='choose' && value.to_s.match?(/\A[0-9]{1,6}\z/)
        target=value.to_i
        next unless target>=first && target<first+rows.length && list[target] && $Trainer.seen?(list[target][0])
        window.index=target
        return :open
      end
    end
    nil
  rescue StandardError=>error
    PFDScene.warn_once('pokedex list',error)
    nil
  end
  def self.entry_input(scene)
    return unless PFDScene.ready?
    ctx=context(scene)
    species=scene.instance_variable_get(:@species)
    index=scene.instance_variable_get(:@index)
    list=scene.instance_variable_get(:@dexlist) || []
    page=scene.instance_variable_get(:@page)
    data=GameData::Species.get(species)
    return unless PFDScene.publish('dex-entry',ctx,index,list.length,page,PFDScene.safe(data.name),data.id_number,$Trainer.owned?(species) ? 1 : 0)
    allowed={'back'=>:back,'dex-prev'=>:up,'dex-next'=>:down,'dex-left'=>:left,'dex-right'=>:right,'dex-use'=>:use}
    PFDScene.actions(ctx).each{|op,_|return allowed[op] if allowed.key?(op)}
    nil
  rescue StandardError=>error
    PFDScene.warn_once('pokedex entry',error)
    nil
  end
end

module PFDPokedexCleanup0312
  def pbEndScene(*args)
    super
  ensure
    PFDScene.idle if defined?(PFDScene)
  end
end
[defined?(PokemonPokedex_Scene) ? PokemonPokedex_Scene : nil,
 defined?(PokemonPokedexInfo_Scene) ? PokemonPokedexInfo_Scene : nil].compact.each do |klass|
  klass.prepend(PFDPokedexCleanup0312) unless klass.ancestors.include?(PFDPokedexCleanup0312)
end
