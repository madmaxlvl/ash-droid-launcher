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
    # code enters Ruby. INFO presents both sides without a launcher setting.
    @pfd_show_opponents = true
    now = PFDScene.clock
    key = [@battle && @battle.object_id, signature[0], @pfd_show_opponents]
    if @pfd_detail_key != key || !@pfd_detail_at || now - @pfd_detail_at >= 0.18
      @pfd_detail_key, @pfd_detail_at = key, now
      @pfd_detail_cache = pfd_battler_fields(signature[0])
    end
    details = @pfd_detail_cache || []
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

  # Information only: reads current battlers on Ruby's VM thread. Type previews
  # use a duplicate move, never damage/accuracy checks, RNG or immunity handlers
  # (those handlers can consume items, heal targets and reveal abilities).
  def pfd_read(object, key, limit = 120)
    PFDScene.safe(pfd_detail_object(object, key))[0, limit]
  end

  def pfd_types(battler)
    Array(pfd_detail_object(battler, :pbTypes)).map(&:to_s).uniq.first(3).join('/')
  end

  def pfd_matchup(move, user, target)
    return '-' if pfd_detail_object(move, :category) == 2
    return '?' unless move.respond_to?(:pbCalcTypeMod) && defined?(Effectiveness::NORMAL_EFFECTIVE)
    copy = move.dup
    type = copy.respond_to?(:pbCalcType) ? copy.pbCalcType(user) : copy.type
    normal = Effectiveness::NORMAL_EFFECTIVE.to_f
    return '?' unless normal > 0
    ratio = copy.pbCalcTypeMod(type, user, target).to_f / normal
    return '?' unless ratio.finite? && ratio >= 0 && ratio <= 64
    ratio.to_s
  rescue StandardError
    '?'
  end

  def pfd_battler_fields(index)
    return [] unless @battle && @battle.respond_to?(:battlers)
    rows = [['U', index].join("\t")]
    battlers = @battle.battlers.each_with_index.select do |b, _|
      b && b.respond_to?(:opposes?) && !(b.respond_to?(:fainted?) && b.fainted?)
    end.first(6)
    battlers.each do |battler, position|
      foe = battler.opposes?(index)
      next if foe && !@pfd_show_opponents
      icon = begin
        pokemon = pfd_detail_object(battler, :pokemon)
        pokemon && defined?(GameData::Species) && GameData::Species.respond_to?(:icon_filename_from_pokemon) ? GameData::Species.icon_filename_from_pokemon(pokemon) : ''
      rescue StandardError
        ''
      end
      rows << ['B', position, foe ? 'foe' : 'ally',
        *[:name, :level, :hp, :totalhp, :status, :attack, :defense,
          :spatk, :spdef, :speed].map { |key| pfd_read(battler, key) },
        pfd_types(battler), pfd_read(battler, :abilityName), PFDScene.safe(icon)[0, 240]].join("\t")
      stages = pfd_detail_object(battler, :stages)
      rows << ['S', position, *[:ATTACK, :DEFENSE, :SPECIAL_ATTACK, :SPECIAL_DEFENSE, :SPEED, :ACCURACY, :EVASION].map do |key|
        value = stages[key] if stages.respond_to?(:[])
        value.is_a?(Numeric) && value.between?(-6,6) ? value.to_i.to_s : ''
      end].join("\t")
      effects = pfd_detail_object(battler, :effects)
      conditions = []
      if pfd_detail_object(battler, :status).to_s == 'POISON' && pfd_detail_object(battler, :statusCount).to_i > 0
        conditions << 'TOXIC'
      end
      if defined?(PBEffects) && effects.respond_to?(:[])
        [:Confusion, :Taunt, :Substitute, :LeechSeed].each do |key|
          next unless PBEffects.const_defined?(key)
          value = effects[PBEffects.const_get(key)]
          present = value.is_a?(Numeric) ? (key == :LeechSeed ? value >= 0 : value > 0) : value == true
          conditions << key.to_s.upcase if present
        end
      end
      rows << ['V', position, conditions.join(',')].join("\t")
      ability = pfd_detail_object(battler, :ability)
      rows << ['A', position, pfd_read(ability, :description, 240), pfd_read(battler, :itemName), pfd_read(battler, :abilityActive?)].join("\t")
      Array(pfd_detail_object(battler, :moves)).first(4).each_with_index do |move, slot|
        next unless move && move.respond_to?(:id) && move.id && !pfd_read(move, :name).empty?
        data = (GameData::Move.try_get(move.id) if defined?(GameData::Move)) rescue nil
        rows << ['M', position, slot, *[:name, :type, :pp, :total_pp, :baseDamage, :accuracy,
          :category, :priority].map { |key| pfd_read(move, key) }, pfd_read(data, :description, 240)].join("\t")
        if position == index
          battlers.each do |target, target_index|
            next unless target.opposes?(index)
            rows << ['E', position, slot, target_index, pfd_matchup(move, battler, target)].join("\t")
          end
        end
      end
    end
    rows
  rescue StandardError => error
    PFDScene.warn_once('battle information', error)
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
