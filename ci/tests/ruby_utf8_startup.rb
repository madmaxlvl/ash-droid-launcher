# Runs on the actual pinned MRI build, never substitutes game/network responses.
# Mirror the native embedding's UTF-8 defaults and game-only $LOAD_PATH.
STDOUT.sync = true
mode = ARGV.shift || 'fixed'
path = Dir.pwd.dup.force_encoding(Encoding::UTF_8)
$LOAD_PATH.replace([path])
puts "Ruby filesystem=#{Encoding.find('filesystem')} locale=#{Encoding.find('locale')} external=#{Encoding.default_external} internal=#{Encoding.default_internal}"
require 'zlib'
puts 'Zlib loaded'
if mode == 'fixed'
  raise 'filesystem encoding mismatch' unless Encoding.find('filesystem') == Encoding::UTF_8
  raise 'locale encoding mismatch' unless Encoding.find('locale') == Encoding::UTF_8
  raise 'external/internal encoding mismatch' unless Encoding.default_external == Encoding::UTF_8 && Encoding.default_internal == Encoding::UTF_8
end
payload = (0..255).to_a.pack('C*') * 8
100.times { raise 'Zlib round trip mismatch' unless Zlib::Inflate.inflate(Zlib::Deflate.deflate(payload)) == payload }
puts '100 binary Zlib round trips passed'
if mode == 'fixed'
  text = "Pok\u00e9mon \u878d\u5408"
  legacy = "Pok\xE9mon".b.force_encoding('Windows-1252')
  raise 'real converter unavailable' unless legacy.encode('UTF-8') == "Pok\u00e9mon"
  helper = "caf\u00e9_helper.rb"
  File.write(helper, "PFD_UTF8_HELPER = 32\n", encoding: 'UTF-8')
  require helper
  raise 'local Unicode require failed' unless PFD_UTF8_HELPER == 32
  file = "\u4fdd\u5b58.rxdata"
  original = { 'name' => text, 'bytes' => payload, 'value' => 32 }
  File.binwrite(file, Marshal.dump(original))
  raise 'binary save mismatch' unless Marshal.load(File.binread(file)) == original
  raise 'Unicode file listing failed' unless Dir.children('.').include?(file)
  File.delete(helper, file)
  puts 'UTF-8 locale/filesystem, real transcoder, Unicode require and binary save round trips passed'
end
