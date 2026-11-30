# The original naming loop keeps its sprites, cursor, tabs and physical input.
# A bottom-screen action uses the same helper and consumes only one input frame.
module PFDNaming028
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
    cursor = scene.instance_variable_get(:@cursorpos)
    focus = if cursor == scene.class.const_get(:OK)
      'done'
    elsif cursor == scene.class.const_get(:BACK)
      'delete'
    elsif cursor.is_a?(Integer) && cursor >= 0
      charset[scene.instance_variable_get(:@mode) || 0][0][cursor].to_s
    else
      ''
    end
    return nil unless PFDScene.publish('name', ctx, scene.instance_variable_get(:@helptext), helper.text,
      minimum, maximum, charset.map { |tab| tab[0] }.join, focus)
    handled = false
    PFDScene.actions(ctx).each do |op, value|
      if op == 'char' && value && value.scan(/./m).length == 1 && charset.any? { |tab| tab[0].include?(value) } && helper.length < maximum
        helper.insert(value); pbPlayCursorSE; scene.send(:pbUpdateOverlay); handled = true
      elsif op == 'delete'
        helper.delete; pbPlayCancelSE; scene.send(:pbUpdateOverlay); handled = true
      elsif op == 'cancel' && minimum == 0
        pbPlayCancelSE; return [:done, '']
      elsif op == 'done' && helper.length >= minimum
        pbSEPlay('GUI naming confirm'); return [:done, helper.text]
      end
    end
    handled ? [:handled] : nil
  rescue StandardError => error
    PFDScene.warn_once('naming', error)
    nil
  end
end
