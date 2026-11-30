module PFDNative
  class << self; attr_accessor :speed, :game_mode; end
  self.speed=100
  def self.requested_speed; speed; end
  def self.game_speed_mode; self.game_mode=true; end
end
module Graphics
  class << self; attr_accessor :renders, :legacy_calls; end
  self.renders=self.legacy_calls=0
  def self.fast_forward_update; self.renders += 1; end
  def self.update; self.legacy_calls += 1; fast_forward_update; end
end
load File.expand_path('../../app/src/main/assets/adapters/speed.rb',__dir__)
raise 'Native frame multiplier would stack' unless PFDNative.game_mode
$CanToggle=true
checks=1
[150,200,300].each do |speed|
  PFDNative.speed=speed
  Graphics.renders=Graphics.legacy_calls=0
  300.times { Graphics.update }
  raise 'Wrong native render ratio or stacked speed wrapper' unless Graphics.renders == 30000/speed && Graphics.legacy_calls == 0
  checks += 1
end
$CanToggle=false
Graphics.renders=0
30.times { Graphics.update }
raise 'Cutscene speed lock ignored' unless Graphics.renders==30
checks += 1
PFDNative.speed=100
Graphics.legacy_calls=0
Graphics.update
raise 'Original 1x wrapper was not restored' unless Graphics.legacy_calls==1 && $GameSpeed==0
checks += 1
module Graphics
  class << self
    alias pfd_test_late_update update
    def update
      @late_calls = (@late_calls || 0) + 1
      pfd_test_late_update
    end
    attr_reader :late_calls
  end
end
Graphics.renders=0
40.times { Graphics.update }
raise 'Late plugin alias recursed or bypassed its frame hook at 1x' unless Graphics.late_calls==40 && Graphics.renders==40
checks += 1
$CanToggle=true
PFDNative.speed=200
Graphics.renders=0
40.times { Graphics.update }
raise 'Late plugin alias recursed or bypassed speed control' unless Graphics.late_calls==80 && Graphics.renders==20
checks += 1
puts "#{checks} game speed/stacking/cutscene-lock checks passed"
