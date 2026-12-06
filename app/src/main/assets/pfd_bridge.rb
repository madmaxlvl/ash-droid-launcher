# Game-owned state and validated commands. No eval, synthetic HTTP or parallel gameplay database.
module PFDScene
  DIR = File.expand_path(ENV['PFD_UI_DIR'] || '.pfd-ui', Dir.pwd)
  @counter = 0
  @checked = @scanned = @sent = 0
  class << self
    attr_accessor :pending
    attr_reader :last_context
    def clock; Process.clock_gettime(Process::CLOCK_MONOTONIC); end
    def context; @counter += 1; "#{Process.pid}-#{@counter}"; end
    def ready?
      now = clock
      return @available if now - @checked < 0.15
      @checked = now
      @available = false
      if defined?(PFDNative)
        token = PFDNative.session.to_s
      else
        file = File.join(DIR, 'ready')
        return false unless File.file?(file) && (Time.now - File.mtime(file)).abs < 4
        token = File.read(file, 128).strip
      end
      return false unless token.match?(/\A[0-9a-f-]{36}\z/)
      if @session != token
        @session = token
        @last = @field = @pending = @field_request = nil
      end
      @available = true
      true
    rescue StandardError
      @available = false
    end
    def warn_once(stage, error)
      @warnings ||= {}
      return if @warnings[stage]
      @warnings[stage] = true
      message = "PFD028 adapter #{stage}: #{error.class}: #{error.message}\n"
      message += Array(error.backtrace).first(12).join("\n") + "\n"
      warn message
      path = ENV['PFD_SESSION_LOG']
      File.open(path, 'ab') { |file| file.write(message) } if path
    rescue StandardError
      nil
    end
    def publish(kind, ctx, *fields)
      return false unless ready?
      signature = [kind, ctx, *fields].map { |v| [v.to_s.encode('UTF-8')].pack('m0') }.join("\n")
      now = clock
      if signature != @last || now - @sent >= 0.6
        values = [@session, '2', kind, ctx, (Time.now.to_f * 1000).to_i, *fields]
        data = values.map { |v| [v.to_s.encode('UTF-8')].pack('m0') }.join("\n") + "\n"
        return false if defined?(PFDNative) && !PFDNative.publish(data)
        unless defined?(PFDNative)
          temp = File.join(DIR, 'state.tmp')
          File.open(temp, 'wb') { |file| file.write(data) }
          File.rename(temp, File.join(DIR, 'state'))
        end
        @last = signature
        @sent = now
        @last_context = ctx
      end
      true
    rescue StandardError => error
      warn_once('publish', error)
      false
    end
    def idle
      battle = $game_temp && $game_temp.respond_to?(:in_battle) && $game_temp.in_battle
      publish(battle ? 'battle_wait' : 'idle', context)
    end
    def safe(value); value.to_s.gsub(/[\t\r\n]/, ' '); end
    def label(value); safe(value.to_s.gsub(/<[^>]*>/, '').gsub(/\\[cC]\[[^\]]*\]/, '')); end
    # Shared by the game's message choices (including language/difficulty) and
    # load menu. The native window still handles physical input and owns index.
    def command_input(window, commands, cancel = 0, help = '', kind = 'prompt')
      return nil unless window && commands.is_a?(Array) && !commands.empty?
      available = ready?
      return nil unless available
      ctx = window.instance_variable_get(:@pfd_command_context)
      if !ctx || ctx != @last_context
        ctx = context
        window.instance_variable_set(:@pfd_command_context, ctx)
      end
      allowed_cancel = cancel.is_a?(Numeric) && cancel != 0
      kind = 'prompt' unless kind == 'load'
      delivered = publish(kind, ctx, window.index, label(help), allowed_cancel ? '1' : '0', *commands.map { |s| label(s) })
      return nil unless delivered
      actions(ctx).each do |op, value|
        if kind == 'load' && op == 'load-page' && ['0','1'].include?(value)
          scene=window.instance_variable_get(:@pfd_load_scene)
          scene.pfd_load_options(window,value=='1') if scene && scene.respond_to?(:pfd_load_options)
          next
        end
        if op == 'back' && allowed_cancel
          return [cancel > 0 ? cancel - 1 : cancel]
        end
        next unless op == 'choose' && value.match?(/\A[0-9]+\z/) && value.to_i < commands.length
        window.index = value.to_i
        return [window.index]
      end
      nil
    rescue StandardError => error
      warn_once('choice prompt', error)
      nil
    end
    def actions(ctx)
      return [] unless ready?
      now = clock
      return [] if now - @scanned < 0.045
      @scanned = now
      if defined?(PFDNative)
        return PFDNative.take(ctx).to_s.split("\n", -1).each_slice(2).filter_map do |op, value|
          [op.unpack1('m0').force_encoding('UTF-8'), value.unpack1('m0').force_encoding('UTF-8')] if op && value && !op.empty?
        end
      end
      Dir.glob(File.join(DIR, '*.cmd')).sort.first(32).filter_map do |file|
        begin
          values = File.binread(file, 4096).split("\n").map { |v| v.unpack1('m0').force_encoding('UTF-8') }
          values[2, 2] if values.length == 4 && values[0] == @session && values[1] == ctx
        rescue StandardError
          nil
        ensure
          File.delete(file) rescue nil
        end
      end
    rescue StandardError
      []
    end
    def quest_log_owned?
      return false unless defined?(PFDQuests0312) && $PokemonBag && $PokemonBag.respond_to?(:pbHasItem?)
      [:NOTEBOOK,:DEVONSCOPE].any? do |item|
        begin
          $PokemonBag.pbHasItem?(item)
        rescue StandardError
          false
        end
      end
    end
    def open_quest_log(scene)
      old_menu=$game_temp.in_menu
      $game_temp.in_menu=true
      nav=$Trainer.respond_to?(:pokenav) ? $Trainer.pokenav : nil
      nav.last_opened_quest_mode=:LIST if nav && nav.respond_to?(:last_opened_quest_mode=)
      scene.send(:pbQuestlog)
    ensure
      $game_temp.in_menu=old_menu
      idle
    end
    def saved_now
      @last_saved_at = Time.now.to_i
    end
    def field(scene)
      return unless ready?
      if $game_temp && $game_temp.respond_to?(:in_battle) && $game_temp.in_battle
        @field_request = @field = nil
        return
      end
      unless $scene == scene && !$game_temp.in_menu && !$game_temp.message_window_showing && !$game_system.menu_disabled && !$game_temp.moving_furniture && !scene.send(:pbMapInterpreterRunning?) && $Trainer
        @field_request = nil
        if @field; @field = nil; idle unless $game_temp.in_menu || $game_temp.menu_calling; end
        return
      end
      @field ||= context
      items = []
      items << 'POKEDEX|Pokédex' if $Trainer.has_pokedex && !$Trainer.pokedex.accessible_dexes.empty?
      items << 'POKEMON|Pokémon' if $Trainer.party_count > 0
      items << 'BAG|Bag' unless scene.send(:pbInBugContest?)
      items << 'PLAYER|Trainer'
      items << 'SAVE|Save' unless scene.send(:pbInSafari?) || scene.send(:pbInBugContest?) || $game_system.save_disabled
      items << 'SAVE_EXIT|Save & Exit' if defined?(PFDSaveExit036) && items.any?{|i|i.start_with?('SAVE|')}
      items << 'OPTIONS|Options'
      items << 'MENU|Game Menu'
      items << 'QUESTS|Quest Log' if quest_log_owned? && scene.respond_to?(:pbQuestlog,true)
      items << 'RETURN_TITLE|Return to Title' if defined?(PFDSaveExit036)
      items << "LAST_SAVE|#{@last_saved_at}" if @last_saved_at
      publish('field', @field, *items)
      actions(@field).each do |op, value|
        if ['save-exit','save-title','return-title'].include?(op) && value.match?(/\A[0-9a-f-]{36}\z/) &&
            items.any?{|i|i.start_with?(op=='return-title' ? 'RETURN_TITLE|' : 'SAVE_EXIT|')}
          @field_request ||= [op,value]
          break
        end
        next unless op == 'open' && !['SAVE_EXIT','RETURN_TITLE','LAST_SAVE'].include?(value) && items.any? { |item| item.split('|', 2)[0] == value }
        @field_request ||= value
        break
      end
      # A touch during a step waits for a legal stationary frame. Walking never
      # clears the visible grid or changes its context. Events cancel the request.
      if @field_request && !$game_player.moving?
        if @field_request.is_a?(Array)
          request=@field_request
          @field_request=@field=nil
          idle
          if defined?(PFDSaveExit036) && items.any?{|i|i.start_with?(request[0]=='return-title' ? 'RETURN_TITLE|' : 'SAVE_EXIT|')}
            destination=request[0]=='save-exit' ? :launcher : :title
            should_save=request[0]!='return-title'
            PFDSaveExit036.run(scene,request[1],destination,should_save)
          end
          return
        end
        if @field_request=='QUESTS'
          @field_request=@field=nil
          idle
          open_quest_log(scene) if quest_log_owned? && scene.respond_to?(:pbQuestlog,true)
          return
        end
        if items.any? { |item| item.split('|', 2)[0] == @field_request }
          @pending = @field_request == 'MENU' ? nil : @field_request
          $game_temp.menu_calling = $game_temp.menu_beep = true
        end
        @field_request = @field = nil
      end
    rescue StandardError => error
      warn_once('field', error)
    end
    def menu_fields(commands)
      commands.map { |cmd| text = cmd.to_s; "#{text[/<icon=menuIcons\/([A-Z]+)>/, 1] || 'MENU'}|#{text.gsub(/<[^>]*>/, '').strip}" }
    end
    def choose_commands(help, commands, selected = 0, helpwindow = nil)
      return nil unless ready? && !commands.empty? && commands.all? { |cmd| cmd.is_a?(String) }
      ctx = context
      selected = [[selected, 0].max, commands.length - 1].min
      window_class = defined?(Window_CommandPokemonColor) ? Window_CommandPokemonColor : Window_CommandPokemon
      window = window_class.new(commands)
      window.index = selected
      window.z = 99999
      pbBottomRight(window)
      if helpwindow
        helpwindow.visible = true
        helpwindow.resizeHeightToFit(help, Graphics.width - window.width)
        helpwindow.text = help
        pbBottomLeft(helpwindow)
      end
      loop do
        Graphics.update; Input.update; window.update; yield
        return nil unless publish('choices', ctx, window.index, safe(help), *commands.map { |cmd| safe(cmd.gsub(/<[^>]*>/, '')) })
        actions(ctx).each do |op, value|
          return -1 if op == 'back'
          if op == 'choose' && value.match?(/\A[0-9]+\z/) && value.to_i < commands.length
            window.index = value.to_i
            return window.index
          end
        end
        return -1 if Input.trigger?(Input::BACK)
        if Input.trigger?(Input::USE); pbPlayDecisionSE; return window.index; end
      end
    rescue StandardError => error
      warn_once('commands', error)
      nil
    ensure
      window.dispose if window && !window.disposed?
      idle
    end
  end
end
module PFDPause025
  def pbShowCommands(commands)
    @pfd_pause_closing = false
    return super unless PFDScene.ready?
    window = @sprites['cmdwindow']
    window.commands = commands
    window.resizeToFit(commands)
    window.index = $PokemonTemp.menuLastChoice
    window.top_row = 0
    ctx = PFDScene.context
    window.visible = true
    items = PFDScene.menu_fields(commands)
    pending = PFDScene.pending
    PFDScene.pending = nil
    if pending && (found = items.index { |item| item.split('|', 2)[0] == pending })
      $PokemonTemp.menuLastChoice = found
      return found
    end
    loop do
      Graphics.update; Input.update; window.update; pbUpdateSceneMap
      ready = PFDScene.publish('menu', ctx, window.index, *items)
      if ready
        PFDScene.actions(ctx).each do |op, value|
          if op == 'back'; @pfd_pause_closing = true; return -1; end
          next unless op == 'choose' && value.match?(/\A[0-9]+\z/) && value.to_i < commands.length
          $PokemonTemp.menuLastChoice = value.to_i
          window.index = value.to_i
          return value.to_i
        end
      end
      if Input.trigger?(Input::BACK); @pfd_pause_closing = true; return -1; end
      if Input.trigger?(Input::USE)
        $PokemonTemp.menuLastChoice = window.index
        return window.index
      end
    end
  ensure
    # A closing pause menu still has native fade frames to draw.
    # Hold the ring through that fade, then retire its context after teardown.
    PFDScene.idle unless @pfd_pause_closing
  end
  def pbEndScene(*args)
    super
  ensure
    @pfd_pause_closing = false
    PFDScene.idle
  end
end
PokemonPauseMenu_Scene.prepend(PFDPause025)

# The game's native Window/SpriteWindow update methods remain untouched. Their
# later alias chains must not capture a prepended cursor wrapper. The touch
# menu draws its own steady selection from the game's current index.
