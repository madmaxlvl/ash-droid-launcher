# SPDX-License-Identifier: GPL-2.0-or-later
# Logs from the actual runtime. Does not substitute game state or claim a boot pass.
module PFD3DSProbe
  LOG = 'sdmc:/rmxp3ds/test/pokefusion-startup.log'
  def self.log(message)
    File.open(LOG, 'a') { |file| file.puts(message) }
    $stderr.puts("PokeFusion3DS: #{message}")
  end
  def self.resources(stage)
    log("stage=#{stage} resources=#{defined?(PFD3DS) ? PFD3DS.status.inspect : 'unavailable'}")
  end
end
Dir.mkdir('sdmc:/rmxp3ds/test') unless Dir.exist?('sdmc:/rmxp3ds/test')
PFD3DSProbe.resources('preload')
at_exit do
  error = $!
  if error && !error.is_a?(SystemExit)
    PFD3DSProbe.log("error=#{error.class}: #{error.message}")
    Array(error.backtrace).first(12).each { |line| PFD3DSProbe.log(line) }
  end
  PFD3DSProbe.resources('exit')
end
