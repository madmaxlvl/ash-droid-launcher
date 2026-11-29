# PokéFusionDS scene bridge: loaded by the game's own script loader.
# Protocol: newline-separated UTF-8 fields encoded using base64. No eval.
module PFDScene
  DIR = File.expand_path('.pfd-ui', Dir.pwd)
  @counter = 0
  @last = nil
  @sent = 0
  class << self
    attr_accessor :pending
    def ready?
      path = File.join(DIR,'ready')
      return false unless File.file?(path) && (Time.now - File.mtime(path)).abs < 3
      token = File.read(path).strip
      return false unless token.match?(/\A[0-9a-f-]{36}\z/)
      if @session != token
        @session = token
        @last = nil
        @field = nil
      end
      true
    rescue StandardError
      false
    end
    def context
      @counter += 1
      "#{Process.pid}-#{@counter}"
    end
    def publish(kind, context, *fields)
      return false unless ready?
      data = [@session,kind,context,*fields].map { |x| [x.to_s.encode('UTF-8')].pack('m0') }.join("\n") + "\n"
      now = Time.now.to_f
      if data != @last || now - @sent >= 0.5
        temp = File.join(DIR,'state.tmp')
        File.open(temp,'wb') { |f| f.write(data) }
        File.rename(temp, File.join(DIR,'state'))
        @last = data
        @sent = now
      end
      true
    rescue StandardError
      false
    end
    def actions(context)
      return [] unless ready?
      files = Dir.glob(File.join(DIR,'*.cmd')).sort.first(32)
      files.filter_map do |path|
        begin
          a = File.binread(path, 4096).split("\n").map { |x| x.unpack1('m0').force_encoding('UTF-8') }
          a[2,2] if a.length >= 3 && a[0] == @session && a[1] == context
        rescue StandardError
          nil
        ensure
          File.delete(path) rescue nil
        end
      end
    rescue StandardError
      []
    end
    def field(scene)
      return unless ready?
      # Only expose shortcuts while the original game permits a menu call.
      unless $scene == scene && !$game_temp.in_menu && !$game_temp.message_window_showing && !$game_system.menu_disabled && !$game_player.moving? && !$game_temp.moving_furniture && !scene.send(:pbMapInterpreterRunning?) && $Trainer
        if @field
          @field=nil
          publish('idle',context)
        end
        return
      end
      @field ||= context
      items = []
      items << 'POKEDEX|Pokédex' if $Trainer.has_pokedex && !$Trainer.pokedex.accessible_dexes.empty?
      items << 'POKEMON|Pokémon' if $Trainer.party_count > 0
      items << 'BAG|Bag' unless scene.send(:pbInBugContest?)
      items << 'POKENAV|PokéNav' if $Trainer.has_pokegear
      items << 'PLAYER|Trainer'
      items << 'SAVE|Save' unless scene.send(:pbInSafari?) || scene.send(:pbInBugContest?) || $game_system.save_disabled
      items << 'OPTIONS|Options'
      items << 'MENU|All menu options'
      publish('field',@field,*items)
      actions(@field).each do |op,arg|
        next unless op == 'open' && items.any? { |x| x.split('|',2)[0] == arg }
        @pending = arg == 'MENU' ? nil : arg
        @field = nil
        $game_temp.menu_calling = true
        $game_temp.menu_beep = true
        break
      end
    rescue StandardError => e
      warn "PFD field: #{e.message}" unless @field_warning
      @field_warning = true
    end
    def menu_fields(commands)
      commands.map do |cmd|
        text=cmd.to_s
        icon=text[/<icon=menuIcons\/([A-Z]+)>/,1] || 'MENU'
        "#{icon}|#{text.gsub(/<[^>]*>/,'').strip}"
      end
    end
  end
end
