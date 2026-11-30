module PFDNaming025
  def pbEntry
    return super unless PFDScene.ready?
    ctx = PFDScene.context
    hidden = %w[bottomtab toptab controls overlay cursor].filter_map { |key| sprite = @sprites[key]; [sprite, sprite.visible] if sprite }
    hidden.each { |sprite, _| sprite.visible = false }
    loop do
      Graphics.update; Input.update; pbUpdate
      charset = self.class.class_variable_get(:@@Characters)
      unless PFDScene.publish('name', ctx, @helptext, @helper.text, @minlength, @maxlength, charset.map { |tab| tab[0] }.join)
        hidden.each { |sprite, visible| sprite.visible = visible unless sprite.disposed? }
        hidden = nil
        return super
      end
      PFDScene.actions(ctx).each do |op, value|
        if op == 'char' && value && value.scan(/./m).length == 1 && charset.any? { |tab| tab[0].include?(value) } && @helper.length < @maxlength
          @helper.insert(value); pbPlayCursorSE; pbUpdateOverlay
        elsif op == 'delete'
          @helper.delete; pbPlayCancelSE; pbUpdateOverlay
        elsif op == 'cancel' && @minlength == 0
          pbPlayCancelSE; return ''
        elsif op == 'done' && @helper.length >= @minlength
          pbSEPlay('GUI naming confirm'); return @helper.text
        end
      end
      if Input.trigger?(Input::BACK); @helper.delete; pbPlayCancelSE; pbUpdateOverlay; end
    end
  ensure
    hidden.each { |sprite, visible| sprite.visible = visible unless sprite.disposed? } if hidden
    PFDScene.idle
    Input.update
  end
end
PokemonEntryScene2.prepend(PFDNaming025)
