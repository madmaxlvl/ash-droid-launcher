# The original battle input loops and engine validators remain authoritative.
module PFDBattle026
  def pfd_battle_publish(kind, signature, window, *fields)
    unless PFDScene.ready?
      window.visible = true if window.respond_to?(:visible=)
      return nil
    end
    if @pfd_battle_key != [kind, signature] || PFDScene.last_context != @pfd_battle_context
      @pfd_battle_key = [kind, signature]
      @pfd_battle_context = PFDScene.context
    end
    ready = PFDScene.publish(kind, @pfd_battle_context, *fields)
    window.visible = !ready if window.respond_to?(:visible=)
    return nil unless ready
    PFDScene.actions(@pfd_battle_context)
  end

  def pfd_command_input(index, window, texts, mode)
    options = texts[1..-1]
    return nil unless options && options.length.between?(1, 8)
    actions = pfd_battle_publish('battle', [index, mode, options], window, window.index, PFDScene.safe(texts[0]), mode, *options.map { |s| PFDScene.safe(s) })
    actions.to_a.each do |op, value|
      return -1 if op == 'back' && mode == 1
      next unless op == 'choose' && value.match?(/\A[0-9]+\z/) && value.to_i < options.length
      return value.to_i
    end
    nil
  rescue StandardError => error
    PFDScene.warn_once('battle command', error); nil
  end

  def pfd_fight_input(index, window, battler, mega)
    enabled = []
    moves = battler.moves.each_with_index.map do |move, i|
      next '' unless move && move.id
      usable = @battle.pbCanChooseMove?(index, i, false)
      enabled << i if usable
      [move.name, move.type, move.pp, move.total_pp, usable ? '1' : '0'].map { |v| PFDScene.safe(v) }.join("\t")
    end
    shift = window.respond_to?(:shiftMode) && window.shiftMode > 0
    registered = mega && @battle.pbRegisteredMegaEvolution?(index)
    actions = pfd_battle_publish('moves', [index, battler.moves.map { |m| m && m.id }, enabled], window,
      window.index, PFDScene.safe(battler.name), mega ? (registered ? '2' : '1') : '0', shift ? '1' : '0', *moves)
    actions.to_a.each do |op, value|
      return -1 if op == 'back'
      return -2 if op == 'mega' && mega
      return -3 if op == 'shift' && shift
      next unless op == 'choose' && value.match?(/\A[0-9]+\z/) && enabled.include?(value.to_i)
      return value.to_i
    end
    nil
  rescue StandardError => error
    PFDScene.warn_once('battle moves', error); nil
  end

  def pfd_target_input(index, window, texts, mode)
    choices = texts.each_with_index.filter_map do |name, i|
      next if name.nil?
      [i, PFDScene.safe(name)].join("\t")
    end
    actions = pfd_battle_publish('targets', [index, mode, texts], window, window.index, mode, *choices)
    actions.to_a.each do |op, value|
      return -1 if op == 'back'
      next unless op == 'choose' && value.match?(/\A[0-9]+\z/) && texts[value.to_i] && (mode == 0 || value.to_i == window.index)
      return value.to_i
    end
    nil
  rescue StandardError => error
    PFDScene.warn_once('battle targets', error); nil
  end

  # Clear every finished context, including exceptions and nested target/party/bag scenes.
  def pbCommandMenuEx(*args)
    super
  ensure
    @pfd_battle_context = @pfd_battle_key = nil
    PFDScene.idle
  end
  def pbFightMenu(*args, &block)
    super
  ensure
    @pfd_battle_context = @pfd_battle_key = nil
    PFDScene.idle
  end
  def pbChooseTarget(*args)
    super
  ensure
    @pfd_battle_context = @pfd_battle_key = nil
    PFDScene.idle
  end
end
PokeBattle_Scene.prepend(PFDBattle026)
