# The original battle input loops and engine validators remain authoritative.
module PFDBattle026
  def pfd_battle_publish(kind, signature, window, *fields)
    unless PFDScene.ready?
      return nil
    end
    if @pfd_battle_key != [kind, signature] || PFDScene.last_context != @pfd_battle_context
      @pfd_battle_key = [kind, signature]
      @pfd_battle_context = PFDScene.context
    end
    # Optional information is read on the existing Ruby VM thread. No Android
    # code enters Ruby, and disabled mode exports none of these attributes.
    details = @pfd_show_opponents ? pfd_opponent_fields(signature[0]) : []
    payload = fields + ["@PFD030_STATS"] + details
    ready = PFDScene.publish(kind, @pfd_battle_context, *payload)
    return nil unless ready
    PFDScene.actions(@pfd_battle_context).reject do |op, value|
      if op == 'opponent-stats' && ['0', '1'].include?(value)
        @pfd_show_opponents = value == '1'
        true
      else
        false
      end
    end
  end

  def pfd_detail_object(object, key)
    object.public_send(key) if object && object.respond_to?(key)
  rescue StandardError
    nil
  end

  def pfd_opponent_fields(index)
    return [] unless @battle && @battle.respond_to?(:battlers)
    rows = []
    count = 0
    @battle.battlers.each_with_index do |battler, position|
      next unless battler && battler.respond_to?(:opposes?) && battler.opposes?(index)
      next if battler.respond_to?(:fainted?) && battler.fainted?
      break if count >= 3
      count += 1
      read = lambda do |object, key, limit = 120|
        object && object.respond_to?(key) ? PFDScene.safe(object.public_send(key))[0, limit] : ''
      rescue StandardError
        ''
      end
      types = if battler.respond_to?(:pbTypes)
        battler.pbTypes.map { |type| defined?(GameData::Type) ? GameData::Type.get(type).name : type.to_s }.join(' / ')
      else
        [read.call(battler, :type1), read.call(battler, :type2)].reject(&:empty?).uniq.join(' / ')
      end
      rows << [position.to_s, *[:name, :level, :hp, :totalhp, :status, :attack, :defense,
        :spatk, :spdef, :speed].map { |key| read.call(battler, key) },
        PFDScene.safe(types)[0, 120], read.call(battler, :abilityName)].join("\t")
      ability = pfd_detail_object(battler, :ability)
      rows << ['A', position, read.call(ability, :description, 240), read.call(battler, :itemName),
        read.call(battler, :abilityActive?)].join("\t")
      Array(pfd_detail_object(battler, :moves)).first(4).each_with_index do |move, slot|
        next unless move && move.respond_to?(:id) && move.id && !read.call(move, :name).empty?
        data = begin
          defined?(GameData::Move) ? GameData::Move.try_get(move.id) : nil
        rescue StandardError
          nil
        end
        description = read.call(data, :description, 240)
        rows << ['M', position, slot, *[:name, :type, :pp, :total_pp, :baseDamage, :accuracy,
          :category, :priority].map { |key| read.call(move, key) }, description].join("\t")
      end
    end
    rows
  rescue StandardError => error
    PFDScene.warn_once('opponent details', error)
    []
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
