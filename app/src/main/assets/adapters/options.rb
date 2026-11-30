# Notify and command the game's existing option window; its original prev/next,
# trigger, setter, description and close paths perform every actual change.
# No prepend/alias wrappers are installed around update.
module PFDOptions027
  def self.input(window, options)
    return nil unless defined?(PFDScene)
    available = PFDScene.ready?
    window.visible = !available
    return nil unless available && window.active
    ctx = window.instance_variable_get(:@pfd_option_context)
    if !ctx || ctx != PFDScene.last_context
      ctx = PFDScene.context
      window.instance_variable_set(:@pfd_option_context, ctx)
    end
    selected = [[window.index, 0].max, options.length].min
    offset = selected / 4 * 4
    rows = (offset...[offset + 4, options.length + 1].min).map do |i|
      if i == options.length
        [i, 'Confirm', '', 'done', '0', '0'].join("\t")
      else
        option = options[i]
        value = window[i]
        button = option.respond_to?(:trigger)
        adjustable = option.respond_to?(:prev) && option.respond_to?(:next)
        text = if option.respond_to?(:values)
          option.values[value].to_s
        elsif option.respond_to?(:optstart)
          (option.optstart + value).to_s
        else
          ''
        end
        [i, PFDScene.label(option.name), PFDScene.label(text), button ? 'button' : adjustable ? 'value' : 'locked',
          adjustable && option.prev(value) != value ? '1' : '0',
          adjustable && option.next(value) != value ? '1' : '0'].join("\t")
      end
    end
    description = selected < options.length ? options[selected].description : ''
    description = description[window[selected]] if description.is_a?(Array)
    delivered = PFDScene.publish('settings', ctx, selected, 'Options', options.length + 1, offset, PFDScene.label(description), *rows)
    window.visible = !delivered
    return nil unless delivered
    PFDScene.actions(ctx).each do |op, value|
      if op == 'back'
        window.instance_variable_set(:@pfd_option_close, true)
        return :close
      elsif op == 'option-page' && %w[previous next].include?(value)
        window.index = [[selected + (value == 'next' ? 4 : -4), 0].max, options.length].min
        return :select
      end
      next unless %w[option-select option-left option-right option-open].include?(op) && value.match?(/\A[0-9]+\z/)
      i = value.to_i
      next if i > options.length
      window.index = i
      if i == options.length
        window.instance_variable_set(:@pfd_option_close, true) if op == 'option-open'
        return :select
      end
      option = options[i]
      return :open if op == 'option-open' && option.respond_to?(:trigger)
      return :left if op == 'option-left' && option.respond_to?(:prev) && !option.respond_to?(:trigger)
      return :right if op == 'option-right' && option.respond_to?(:next) && !option.respond_to?(:trigger)
      return :select if op == 'option-select'
    end
    nil
  rescue StandardError => error
    window.visible = true
    PFDScene.warn_once('options', error)
    nil
  end

  def self.close?(window)
    value = window.instance_variable_get(:@pfd_option_close)
    window.instance_variable_set(:@pfd_option_close, nil)
    value
  end
end
