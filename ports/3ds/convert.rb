#!/usr/bin/env ruby
# SPDX-License-Identifier: GPL-3.0-or-later
# Infinite Fusion source discovery for the external, pinned rmxp3ds converter.
require 'optparse'
opts = { preloads: [] }
parser = OptionParser.new do |p|
  p.on('--converter-root DIR') { |v| opts[:converter] = v }
  p.on('--game DIR') { |v| opts[:game] = v }
  p.on('--out DIR') { |v| opts[:out] = File.expand_path(v) }
  p.on('--id ID') { |v| opts[:id] = v }
  p.on('--height N', Integer) { |v| opts[:height] = v }
  p.on('--patch-set DIR') { |v| opts[:patch_set] = File.expand_path(v) }
  p.on('--runtime FILE') { |v| opts[:runtime] = File.expand_path(v) }
  p.on('--dry-run') { opts[:dry_run] = true }
end
parser.parse!
abort('Expected --converter-root, --game and --out') unless opts.values_at(:converter, :game, :out).all?
require File.join(File.expand_path(opts[:converter]), 'convert/lib/rmxp3ds/package')

class InfiniteFusion3DSGame < RMXP3DS::Game
  def initialize(path)
    super
    files.grep(%r{\AData/Scripts/.*\.rb\z}).each do |relative|
      source = File.binread(File.join(dir, relative))
      raise RMXP3DS::ConvertError, "Oversized Ruby script: #{relative}" if source.bytesize > 4*1024*1024
      @sections << Section.new(relative, relative, source)
    end
    @script_text = nil
    @profile = {id: 'infinite-fusion-loose', name: 'Infinite Fusion (loose Ruby scripts)', patch_set: nil}
  end
end

begin
  package = RMXP3DS::Package.new(InfiniteFusion3DSGame.new(opts[:game]), opts)
  success = package.run(dry_run: opts[:dry_run])
  puts package.report
  exit(success ? 0 : 1)
rescue RMXP3DS::ConvertError, SystemCallError => error
  warn "Pokefusion3DS preparation: #{error.message}"
  exit 1
end
