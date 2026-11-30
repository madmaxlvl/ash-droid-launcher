module PFDParty025
  def pbChoosePokemon(*args)
    @pfd_party_context = PFDScene.context
    super
  ensure
    @pfd_party_context = nil
    PFDScene.idle
  end
  def pfd_party_input
    return nil unless @pfd_party_context && PFDScene.ready? && !@multiselect
    fields = @party.map do |pokemon|
      icon = (GameData::Species.respond_to?(:icon_filename_from_pokemon) ? GameData::Species.icon_filename_from_pokemon(pokemon) : '') rescue ''
      item = (pokemon.item ? GameData::Item.get(pokemon.item).name : '') rescue ''
      [pokemon.name, pokemon.level, pokemon.hp, pokemon.totalhp, pokemon.status, item, pokemon.egg? ? '1' : '0', icon].map { |v| PFDScene.safe(v) }.join("\t")
    end
    PFDScene.publish('party', @pfd_party_context, @activecmd, *fields)
    PFDScene.actions(@pfd_party_context).each do |op, value|
      if op == 'back'; pbPlayCloseMenuSE; return [-1]
      elsif op == 'choose' && value.match?(/\A[0-9]+\z/) && value.to_i < @party.length && @party[value.to_i]
        @activecmd = value.to_i
        @sprites.each { |key, sprite| sprite.selected = (key == "pokemon#{@activecmd}") if key.match?(/\Apokemon[0-9]+\z/) && sprite.respond_to?(:selected=) }
        pbPlayDecisionSE; return [@activecmd]
      end
    end
    nil
  rescue StandardError => error
    PFDScene.warn_once('party', error); PFDScene.idle; nil
  end
  def pbShowCommands(help, commands, index = 0)
    result = PFDScene.choose_commands(help, commands, index, @sprites['helpwindow']) { update }
    return result unless result.nil?
    super
  end
end
PokemonParty_Scene.prepend(PFDParty025)
