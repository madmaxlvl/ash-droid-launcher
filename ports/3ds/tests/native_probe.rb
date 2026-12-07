# SPDX-License-Identifier: GPL-2.0-or-later
# Synthetic runtime checks. A pass does not mean Infinite Fusion itself is playable.
checks = 0
info = {}
failure = nil
begin
check = lambda { |value, message| raise message unless value; checks += 1 }
check.call(RUBY_VERSION == '3.1.3', 'Unexpected Ruby version')
check.call(defined?(PFD3DS), 'Native diagnostics binding is absent')
check.call(PFD3DS::SOURCE_COMMIT.match?(/\A[0-9a-f]{40}\z/), 'Missing source identity')
info = PFD3DS.status
check.call(info['new_3ds'] == true, 'Probe is targeting the New 3DS family')
check.call(info['heap_bytes'] > 0, 'Missing actual heap size')
check.call(info['linear_heap_bytes'] > 0, 'Missing actual linear heap size')
check.call(info['malloc_used_bytes'] > 0 && info['malloc_used_bytes'] <= info['heap_bytes'], 'Invalid allocation measurements')
check.call(info['linear_free_bytes'] <= info['linear_heap_bytes'], 'Invalid linear heap measurements')
Graphics.resize_screen(512,384)
check.call(Graphics.width == 512 && Graphics.height == 384, 'Logical game resolution changed')
image = Bitmap.new(64,64)
image.fill_rect(0,0,64,64,Color.new(245,250,255))
pixel = image.get_pixel(32,32)
check.call([pixel.red,pixel.green,pixel.blue] == [245,250,255], 'Native bitmap rendering failed')
image.dispose
rescue StandardError => error
  failure = "#{error.class}: #{error.message}"
end

Dir.mkdir('sdmc:/rmxp3ds/test') unless Dir.exist?('sdmc:/rmxp3ds/test')
identity = defined?(PFD3DS) ? "version=#{PFD3DS::PORT_VERSION} commit=#{PFD3DS::SOURCE_COMMIT}" : 'binding=absent'
line = "PFD3DS_NATIVE #{failure ? 'FAIL' : 'PASS'} checks=#{checks} #{identity} heap=#{info['heap_bytes']} used=#{info['malloc_used_bytes']}"
line += " error=#{failure.gsub(/[\r\n]/, ' ')}" if failure
File.write('sdmc:/rmxp3ds/test/pokefusion-native.txt', line + "\n")
$stderr.puts(line)

# The same script runs in automation and in the downloadable hardware self-check.
# It stays visible on a console; only the harness's explicit marker enables auto-exit.
Graphics.resize_screen(512,384)
panel = Sprite.new
panel.bitmap = Bitmap.new(512,384)
canvas = panel.bitmap
canvas.fill_rect(0,0,512,384,Color.new(239,245,252))
canvas.fill_rect(0,0,512,70,Color.new(213,37,62))
canvas.font.size = 32
canvas.font.bold = true
canvas.font.color = Color.new(255,255,255)
canvas.draw_text(22,10,468,48,'PokeFusion3DS')
canvas.font.size = 24
canvas.font.color = failure ? Color.new(176,22,41) : Color.new(12,116,66)
canvas.draw_text(22,82,468,34,failure ? 'NATIVE CHECK FAILED' : "#{checks} NATIVE CHECKS PASSED")
canvas.font.bold = false
canvas.font.size = 21
canvas.font.color = Color.new(23,38,62)
model = info['new_3ds'].nil? ? 'Unknown model' : info['new_3ds'] ? 'New 3DS family' : 'Original 3DS family'
rows = [model,
        format('Heap: %.1f MiB    Used: %.1f MiB', info.fetch('heap_bytes',0)/1048576.0, info.fetch('malloc_used_bytes',0)/1048576.0),
        'Logical screen: 512 x 384',
        failure ? failure[0,44] : 'Ruby, bindings and bitmap checks completed.']
rows.each_with_index { |text,index| canvas.draw_text(22,128+index*32,468,32,text) }
canvas.fill_rect(16,270,480,54,Color.new(255,218,85))
canvas.font.size = 19
canvas.draw_text(28,272,456,24,'ENGINE TEST ONLY')
canvas.draw_text(28,296,456,24,'Infinite Fusion gameplay is not verified.')
canvas.draw_text(22,341,468,28,'B: close    Logs: /rmxp3ds/test/')
automatic = File.exist?('sdmc:/rmxp3ds/test/autoexit')
frames = 0
loop do
  Graphics.update
  Input.update
  frames += 1
  break if Input.trigger?(Input::B) || (automatic && frames >= 180)
end
canvas.dispose
panel.dispose
exit
