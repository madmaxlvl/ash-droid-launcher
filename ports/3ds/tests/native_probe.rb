# SPDX-License-Identifier: GPL-2.0-or-later
# Synthetic runtime checks. A pass does not mean Infinite Fusion itself is playable.
checks = 0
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
10.times { Graphics.update }
Dir.mkdir('sdmc:/rmxp3ds/test') unless Dir.exist?('sdmc:/rmxp3ds/test')
line = "PFD3DS_NATIVE PASS checks=#{checks} version=#{PFD3DS::PORT_VERSION} commit=#{PFD3DS::SOURCE_COMMIT} heap=#{info['heap_bytes']} used=#{info['malloc_used_bytes']}"
File.write('sdmc:/rmxp3ds/test/pokefusion-native.txt', line + "\n")
$stderr.puts(line)
exit
