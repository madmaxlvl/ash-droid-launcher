# The game owns the character tables, active tab, cursor, text and limits on both screens.
module PFDNaming028
  MARKER = '@PFD_NAME_0310'

  def self.publish(scene, helper, charset, ctx)
    mode = scene.instance_variable_get(:@mode) || 0
    cursor = scene.instance_variable_get(:@cursorpos) || 0
    columns = scene.class.const_get(:ROWS)
    rows = scene.class.const_get(:COLUMNS)
    focus = cursor == scene.class.const_get(:OK) ? 'done' : cursor == scene.class.const_get(:BACK) ? 'delete' : cursor >= 0 ? charset[mode][0][cursor].to_s : ''
    caret = helper.respond_to?(:cursor) ? helper.cursor : helper.length
    PFDScene.publish('name', ctx, scene.instance_variable_get(:@helptext), helper.text,
      scene.instance_variable_get(:@minlength), scene.instance_variable_get(:@maxlength),
      charset.map { |tab| tab[0].join }.join, focus, MARKER, mode, cursor, caret, columns, rows, charset.length,
      *charset.flat_map { |tab| [PFDScene.safe(tab[1]), tab[0].join] })
  end

  def self.focus(scene, index)
    scene.instance_variable_set(:@cursorpos, index)
    scene.instance_variable_get(:@sprites)['cursor'].setCursorPos(index)
  end

  def self.input(scene)
    return nil unless defined?(PFDScene) && PFDScene.ready?
    helper = scene.instance_variable_get(:@helper)
    charset = scene.class.class_variable_get(:@@Characters)
    minimum = scene.instance_variable_get(:@minlength)
    maximum = scene.instance_variable_get(:@maxlength)
    ctx = scene.instance_variable_get(:@pfd_name_context)
    if !ctx || ctx != PFDScene.last_context
      ctx = PFDScene.context
      scene.instance_variable_set(:@pfd_name_context, ctx)
    end
    return nil unless publish(scene, helper, charset, ctx)
    handled = false
    PFDScene.actions(ctx).each do |op, value|
      if op == 'name-tab' && value.to_s.match?(/\A[0-3]\z/) && value.to_i < charset.length
        tab = value.to_i
        focus(scene, scene.class.const_get(:MODE1) + tab)
        scene.send(:pbChangeTab, tab) if scene.instance_variable_get(:@mode) != tab
        handled = true
      elsif op == 'name-key' && (match = /\A([0-3]):([0-9]{1,3})\z/.match(value.to_s))
        tab, slot = match.captures.map(&:to_i)
        next unless tab == scene.instance_variable_get(:@mode) && tab < charset.length
        glyph = charset[tab][0][slot]
        next unless maximum > 0 && glyph && glyph.scan(/./m).length == 1
        # Use the native full-name replacement behavior, never append beyond max.
        helper.delete if helper.length >= maximum
        helper.insert(glyph)
        focus(scene, helper.length >= maximum ? scene.class.const_get(:OK) : slot)
        pbPlayCursorSE; scene.send(:pbUpdateOverlay); handled = true
      elsif op == 'char' && value && value.scan(/./m).length == 1 && charset.any? { |tab| tab[0].include?(value) } && helper.length < maximum
        # Compatibility with an already queued old-protocol key.
        helper.insert(value); pbPlayCursorSE; scene.send(:pbUpdateOverlay); handled = true
      elsif op == 'delete'
        focus(scene, scene.class.const_get(:BACK))
        helper.delete; pbPlayCancelSE; scene.send(:pbUpdateOverlay); handled = true
      elsif ['cancel', 'back'].include?(op) && minimum == 0
        pbPlayCancelSE; return [:done, '']
      elsif op == 'done' && helper.length >= minimum && helper.length <= maximum
        focus(scene, scene.class.const_get(:OK))
        pbSEPlay('GUI naming confirm'); return [:done, helper.text]
      end
    end
    handled ? [:handled] : nil
  rescue StandardError => error
    PFDScene.warn_once('naming', error)
    nil
  end
end

module PFDNaming0310
  def pbUpdate
    super
    return unless @sprites && @helper && @maxlength
    # Native naming creates one underline sprite for every possible character.
    # Keep only its insertion caret while the synchronized DS keyboard is active.
    synchronized = defined?(PFDScene) && PFDScene.ready?
    caret = @helper.respond_to?(:cursor) ? @helper.cursor : @helper.length
    caret = [[caret, 0].max, @maxlength - 1].min
    @maxlength.times do |i|
      blank = @sprites["blank#{i}"]
      blank.visible = !synchronized || i == caret if blank && blank.respond_to?(:visible=)
    end
  end
end
PokemonEntryScene2.prepend(PFDNaming0310)
