# Use the game's existing frame-skip mechanism, respecting cutscene speed locks.
# This bypasses the original speed wrapper only while an app speed is selected,
# so the two multipliers cannot stack. OpenAL pitch and sample rates are untouched.
if defined?(PFDNative) && Graphics.respond_to?(:fast_forward_update)
  module PFDGameSpeed026
    def update
      desired = PFDNative.requested_speed
      if @pfd_desired != desired
        @pfd_desired = desired
        @pfd_budget = 0
        $GameSpeed = $frame = 0
      end
      return super if desired == 100
      effective = $CanToggle == false ? 100 : desired
      @pfd_budget = 0 if @pfd_effective != effective
      @pfd_effective = effective
      @pfd_budget += 100
      return if @pfd_budget < effective
      @pfd_budget -= effective
      fast_forward_update
    end
  end
  Graphics.singleton_class.prepend(PFDGameSpeed026)
  PFDNative.game_speed_mode
end
