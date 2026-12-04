# Only installed after the original native save method passes compatibility checks.
module PFDSaveExit036
  def self.run(scene,nonce)
    old_menu=$game_temp.in_menu
    saved=false
    $game_temp.in_menu=true
    save_scene=PokemonSave_Scene.new
    screen=PokemonSaveScreen.new(save_scene)
    saved=screen.pbSaveScreen==true
    PFDScene.publish('save-exit-result','0-0',nonce,saved ? 'saved' : 'not-saved')
  rescue StandardError=>error
    PFDScene.warn_once('save before exit',error)
    PFDScene.publish('save-exit-result','0-0',nonce,'failed')
  ensure
    begin
      viewport=save_scene.instance_variable_get(:@viewport) if save_scene
      save_scene.pbEndScreen if viewport && !viewport.disposed?
    rescue StandardError
      nil
    end
    $game_temp.in_menu=old_menu
    PFDScene.idle
  end
end
