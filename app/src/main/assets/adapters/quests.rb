# This calls the installed game's Questlog; it does not create a separate quest tracker.
module PFDQuests0312
  def handle_input
    handled=pfd_quest_input
    handled.nil? ? super : handled
  end
  def pfd_quest_input
    return nil unless PFDScene.ready?
    ctx=@pfd_quest_context
    if !ctx || ctx!=PFDScene.last_context
      ctx=PFDScene.context
      @pfd_quest_context=ctx
    end
    selected=@scene==self.class::SCENE_MAIN ? @main_menu_index : @quest_list_menu_index
    entries=@scene==self.class::SCENE_MAIN ? @modes : @filtered_quests
    first=(selected/6)*6
    title=@current_mode ? @current_mode.name : 'Quest Log'
    if @scene==self.class::SCENE_DETAIL
      quest=entries[selected]
      fields=[@scene,selected,entries.length,0,title,quest ? PFDScene.safe(quest.name) : '',
        quest ? quest.desc.to_s[0,12000].gsub(/\\n/,"\n") : '',quest ? PFDScene.safe(quest.location) : '']
    else
      rows=entries[first,6].to_a.each_with_index.map do |item,offset|
        label=@scene==self.class::SCENE_MAIN ? item.button_text : item.name
        count=@scene==self.class::SCENE_MAIN ? item.filter_quests($Trainer.quests).length : (item.completed ? 'Completed' : 'Active')
        [first+offset,PFDScene.safe(label),count].join("\t")
      end
      fields=[@scene,selected,entries.length,first,title,*rows]
    end
    return nil unless PFDScene.publish('quests',ctx,*fields)
    PFDScene.actions(ctx).each do |op,value|
      if op=='back'
        return true if @scene==self.class::SCENE_MAIN || @scene==self.class::SCENE_DETAIL
        return_to_main
        return false
      elsif op=='choose' && value.to_s.match?(/\A[0-9]{1,4}\z/)
        index=value.to_i
        next unless index>=first && index<first+6 && index<entries.length
        if @scene==self.class::SCENE_MAIN
          show_quest_list(index)
        elsif @scene==self.class::SCENE_LIST
          delta=index-@quest_list_menu_index
          delta.abs.times{move_selection(delta>0 ? :DOWN : :UP)}
          show_quest_detail
        end
        return false
      elsif op=='scroll' && value.to_s.match?(/\A-?[0-9]{1,2}\z/) && @scene!=self.class::SCENE_DETAIL
        step=[[value.to_i,-6].max,6].min
        step.abs.times{@scene==self.class::SCENE_MAIN ? switch_button(step>0 ? :DOWN : :UP) : move_selection(step>0 ? :DOWN : :UP)}
        return false
      end
    end
    nil
  rescue StandardError=>error
    PFDScene.warn_once('quest log',error)
    nil
  end
  def cleanup(*args)
    super
  ensure
    PFDScene.idle if defined?(PFDScene)
  end
end
Questlog.prepend(PFDQuests0312)
