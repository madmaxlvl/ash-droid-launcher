# Use the game's existing frame-skip mechanism, respecting cutscene speed locks.
# This bypasses the original speed wrapper only while an app speed is selected,
# so the two multipliers cannot stack. OpenAL pitch and sample rates are untouched.
if defined?(PFDNative) && Graphics.respond_to?(:fast_forward_update)
  # Capture concrete methods, not a super call through a prepended module.
  # A later game plugin can safely alias Graphics.update without capturing a
  # wrapper whose super dispatch would return to that plugin's new method.
  pfd_legacy_update = Graphics.method(:update)
  pfd_render_update = Graphics.method(:fast_forward_update)
  Graphics.define_singleton_method(:update) do
      desired = PFDNative.requested_speed
      if @pfd_desired != desired
        @pfd_desired = desired
        @pfd_budget = 0
        $GameSpeed = $frame = 0
      end
      return pfd_legacy_update.call if desired == 100
      effective = $CanToggle == false ? 100 : desired
      @pfd_budget = 0 if @pfd_effective != effective
      @pfd_effective = effective
      @pfd_budget += 100
      return if @pfd_budget < effective
      @pfd_budget -= effective
      pfd_render_update.call
  end
  PFDNative.game_speed_mode
end
