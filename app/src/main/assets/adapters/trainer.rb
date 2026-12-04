# The native Trainer Card keeps ownership of page changes, dialogs and teardown.
module PFDTrainer036
  def pbTrainerCard(*args)
    @pfd_trainer_context = PFDScene.context
    super
  ensure
    @pfd_trainer_context = nil
    PFDScene.idle
  end
  def pfd_trainer_input
    return nil unless PFDScene.ready?
    @pfd_trainer_context=PFDScene.context if !@pfd_trainer_context || @pfd_trainer_context!=PFDScene.last_context
    read=lambda{|o,k|o&&o.respond_to?(k) ? PFDScene.safe(o.public_send(k))[0,120] : ''}
    dex=$Trainer.respond_to?(:pokedex) ? $Trainer.pokedex : nil
    elapsed=Graphics.frame_rate>0 ? Graphics.frame_count/Graphics.frame_rate : 0
    count=lambda{|key|v=$Trainer.public_send(key) if $Trainer.respond_to?(key);v.respond_to?(:size) ? v.size : ''}
    PFDScene.publish('trainer',@pfd_trainer_context,read.call($Trainer,:name),read.call($Trainer,:id),@page,self.class::TOTAL_PAGES,
      read.call($Trainer,:money),read.call(dex,:owned_count),read.call(dex,:seen_count),read.call($Trainer,:badge_count),"#{elapsed/3600}h #{elapsed/60%60}m",read.call($Trainer,:cosmetics_money),count.call(:unlocked_clothes),count.call(:unlocked_hats))
    PFDScene.actions(@pfd_trainer_context).each do |op,value|
      return 'back' if op=='back'
      return 'page' if op=='trainer-page'
      return 'actions' if op=='trainer-actions'
    end
    nil
  rescue StandardError=>e
    PFDScene.warn_once('trainer card',e);nil
  end
end
PokemonTrainerCard_Scene.prepend(PFDTrainer036)
