module PFDBag025
  def pbChooseItem(*args)
    @pfd_bag_context = PFDScene.context
    @pfd_bag_signature = nil
    super
  ensure
    @pfd_bag_context = nil
    @pfd_bag_signature = nil
    PFDScene.idle
  end
  def pfd_bag_input(window, pocket)
    return nil unless @pfd_bag_context && PFDScene.ready?
    if window.sorting
      if @pfd_bag_signature
        @pfd_bag_context = PFDScene.context
        @pfd_bag_signature = nil
        PFDScene.idle
      end
      return nil
    end
    indices = @filterlist ? @filterlist[window.pocket] : (0...pocket.length).to_a
    signature = [window.pocket, indices.map { |index| pocket[index][0] }]
    if signature != @pfd_bag_signature
      @pfd_bag_context = PFDScene.context if @pfd_bag_signature
      @pfd_bag_signature = signature
    end
    offset = [[window.index / 6 * 6, [(indices.length - 1) / 6 * 6, 0].max].min, 0].max
    fields = indices[offset, 6].to_a.map do |index|
      item, quantity = pocket[index]
      data = GameData::Item.get(item)
      icon = (GameData::Item.respond_to?(:icon_filename) ? GameData::Item.icon_filename(item) : '') rescue ''
      [data.name, quantity, icon].map { |v| PFDScene.safe(v) }.join("\t")
    end
    PFDScene.publish('bag', @pfd_bag_context, window.index, PokemonBag.pocketNames[window.pocket], window.pocket, PokemonBag.numPockets, indices.length, offset, *fields)
    PFDScene.actions(@pfd_bag_context).each do |op, value|
      if op == 'back'; pbPlayCloseMenuSE; return ['back']
      elsif op == 'choose' && value.match?(/\A[0-9]+\z/) && value.to_i < indices.length
        window.index = value.to_i; @bag.setChoice(window.pocket, window.index); pbRefresh
        selected = window.item
        next unless selected
        pbPlayDecisionSE; return ['choose', selected]
      elsif op == 'pocket' && %w[left right].include?(value)
        return ['pocket', value]
      elsif op == 'page' && %w[previous next].include?(value) && !indices.empty?
        window.index = [[window.index + (value == 'next' ? 6 : -6), 0].max, indices.length - 1].min
        pbPlayCursorSE
      end
    end
    nil
  rescue StandardError => error
    @pfd_bag_context = PFDScene.context
    @pfd_bag_signature = nil
    PFDScene.warn_once('bag', error); PFDScene.idle; nil
  end
  def pbShowCommands(help, commands, index = 0)
    result = PFDScene.choose_commands(help, commands, index, @sprites['helpwindow']) { pbUpdate }
    return result unless result.nil?
    super
  end
end
PokemonBag_Scene.prepend(PFDBag025)
