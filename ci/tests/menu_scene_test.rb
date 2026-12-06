# Runs the actual patched message, load and options loops. The engine rendering
# and physical-input fixtures are bounded; no gameplay verification is claimed.
require 'ostruct'
patched, reference, edition = ARGV
raise 'Expected patched root, reference root and edition' unless edition
VAR_COMMAND_WINDOW_INDEX = 5
module Settings
  GAME_ID = 0
  LANGUAGES = [[['English', 'en.dat'], ['Français', 'fr.dat'], ['Español', 'es.dat']]]
end
module MessageConfig; FONT_NAME_CHINESE = 'Fixture'; end
module PFDNative
  class << self; attr_accessor :packets, :live, :fail_publish; end
  self.packets = []; self.live = true
  def self.session; live ? '11111111-2222-3333-4444-555555555555' : ''; end
  def self.publish(packet)
    return false if fail_publish
    packets << packet.lines(chomp: true).map { |v| v.unpack1('m0').force_encoding('UTF-8') }
    true
  end
end
module Graphics
  class << self; attr_accessor :frames; end
  self.frames = 0
  def self.update
    self.frames += 1
    raise 'Game menu loop did not terminate' if frames > 100
  end
end
module Input
  UP=1; DOWN=2; LEFT=3; RIGHT=4; USE=5; BACK=6
  class << self; attr_accessor :keys, :sequence; end
  self.keys = []; self.sequence = []
  def self.update; self.keys = sequence.shift || []; end
  def self.trigger?(key); keys.include?(key); end
  def self.repeat?(key); keys.include?(key); end
end
class Color; def initialize(*_args); end; end
class Window_DrawableCommand
  class << self; attr_accessor :last; end
  attr_accessor :index, :visible, :active, :contents, :z, :height, :width, :text, :letterbyletter
  attr_accessor :commands
  attr_reader :disposed
  def initialize(*_args)
    @index=0;@active=@visible=true;@height=160;@width=400;@text='';@letterbyletter=true
    @contents=OpenStruct.new(font:OpenStruct.new)
  end
  def update
    return unless active
    count = respond_to?(:itemCount) ? itemCount : @commands.length
    @index = (@index + 1) % count if Input.repeat?(Input::DOWN)
    @index = (@index - 1) % count if Input.repeat?(Input::UP)
  end
  def resizeToFit(*_args); end
  def refresh; end
  def dispose; @disposed=true; end
  def disposed?; !!@disposed; end
  def setSkin(_skin); end
end
class Window_CommandPokemon < Window_DrawableCommand
  def initialize(commands)
    super();@commands=commands;Window_DrawableCommand.last=self
  end
end
class Window_CommandPokemonEx < Window_CommandPokemon; end
class SpriteWindow_Base < Window_DrawableCommand; end
class SpriteWrapper; end
class PokemonPauseMenu_Scene; end
def pbUpdateSceneMap; end
def pbPositionNearMsgWindow(*_args); end
def pbPlayCursorSE; end
def pbUpdateSpriteHash(sprites); sprites.each_value { |s| s.update if s.respond_to?(:update) }; end
def pbActivateWindow(sprites, key)
  sprites[key].active=true
  yield
ensure
  sprites[key].active=false
end
def _INTL(text, *_args); text; end
$PokemonTemp = OpenStruct.new
$PokemonSystem = OpenStruct.new(frame:0, textskin:0)
$game_variables = Hash.new(0)
assets=File.expand_path('../../app/src/main/assets', __dir__)
load File.join(assets,'pfd_bridge.rb')
load File.join(patched, edition, '011_Messages.rb')
load File.join(patched, edition, '015_UI_Options.rb')
load File.join(patched, edition, '013_UI_Load.rb')
language_source=File.read(File.join(reference, edition, '001_Utilities.rb'))
language_method=language_source[/^def pbChooseLanguage\n.*?^end\b/m]
raise 'Official language helper changed' unless language_method
eval(language_method, TOPLEVEL_BINDING, 'official pbChooseLanguage')
queue=[]
PFDScene.define_singleton_method(:actions) { |_ctx| queue.shift || [] }
checks=0
reset=lambda do |actions, keys=[]|
  queue.replace(actions);Input.sequence=keys;Input.keys=[];Graphics.frames=0;PFDNative.packets.clear
  PFDScene.instance_variable_set(:@checked,0)
end
reset.call([[['choose','-1'],['choose','9'],['choose','1']]], [[Input::DOWN,Input::USE]])
result=pbShowCommands(nil,['Easy','Normal','Hard'],0)
raise 'Prompt index validation or touch/physical precedence failed' unless result==1 && Window_DrawableCommand.last.index==1
checks+=1
raise 'Top command window was hidden or not disposed by the game' unless Window_DrawableCommand.last.visible && Window_DrawableCommand.last.disposed?
checks+=1
raise 'Mandatory choices exposed cancel' unless PFDNative.packets.any? { |p| p[2]=='prompt' && p[7]=='0' }
checks+=1
reset.call([[['back','']],[['choose','2']]])
raise 'Required prompt accepted cancel' unless pbShowCommands(nil,['Easy','Normal','Hard'],0)==2
checks+=1
[[2,1],[-1,-1]].each do |cancel, expected|
  reset.call([[['back','']]])
  raise 'Game-defined cancel result changed' unless pbShowCommands(nil,['A','B'],cancel)==expected
  checks+=1
end
$game_variables[VAR_COMMAND_WINDOW_INDEX]=2
reset.call([[['choose','2']]])
raise 'Actual language helper did not select Spanish' unless pbChooseLanguage==2
raise "Language highlight ignored saved command index: #{PFDNative.packets.inspect}" unless PFDNative.packets.any? { |p| p[2]=='prompt' && p[5]=='2' && p[8..-1]==['English','Français','Español'] }
checks+=1
$game_variables[VAR_COMMAND_WINDOW_INDEX]=0
msg=OpenStruct.new(text:'Choose difficulty',letterbyletter:true,width:400,y:200)
def msg.update; end
reset.call([[['choose','1']]])
raise 'Help-backed choices did not return native index' unless pbShowCommandsWithHelp(msg,['Easy','Hard'],['Lower difficulty','Higher difficulty'],-1)==1 && msg.letterbyletter
checks+=1
PFDNative.live=false
reset.call([],[[Input::DOWN,Input::USE]])
raise 'Disconnected prompt failed native fallback' unless pbShowCommands(nil,['A','B'],0)==1 && Window_DrawableCommand.last.visible
checks+=1
PFDNative.live=true
PFDNative.fail_publish=true
reset.call([],[[Input::DOWN,Input::USE]])
raise 'Failed publication hid the native prompt fallback' unless pbShowCommands(nil,['A','B'],0)==1 && Window_DrawableCommand.last.visible
checks+=1
PFDNative.fail_publish=false

saved={difficulty:0,volume:0}
opened=0
options=[EnumOption.new('Difficulty',['Easy','Normal','Hard'],proc {saved[:difficulty]},proc {|v|saved[:difficulty]=v},['Easy rules','Normal rules','Hard rules']),
         SliderOption.new('Volume',0,100,10,proc {saved[:volume]},proc {|v|saved[:volume]=v},'Volume'),
         ButtonOption.new('System',proc {opened+=1},'Open system settings')]
make_scene=lambda do
  window=Window_PokemonOption.new(options,0,0,400,200)
  options.each_with_index { |o,i| window.setValueNoRefresh(i,o.get || 0) }
  title=Object.new;def title.update; end
  textbox=OpenStruct.new(text:'',mustUpdateDescription:false)
  def textbox.update; end
  scene=PokemonOption_Scene.new
  scene.instance_variable_set(:@PokemonOptions,options)
  scene.instance_variable_set(:@sprites,{'option'=>window,'title'=>title,'textbox'=>textbox})
  [scene,window]
end
scene,window=make_scene.call
reset.call([[['option-right','0']],[['option-right','0']],[['option-left','0']],[['option-right','1']],[['option-open','2']],[['option-open','3']]])
scene.pbOptions
raise 'Native option setters did not receive actual values' unless saved=={difficulty:1,volume:10}
checks+=1
raise 'Game submenu trigger did not run exactly once' unless opened==1
checks+=1
raise 'Settings must remain visible on top and be mirrored as structured bottom options' unless PFDNative.packets.any? { |p| p[2]=='settings' && p.any? { |s| s.include?('Difficulty') && s.include?('Normal') } } && window.visible
checks+=1
raise 'Finished settings context remained active' unless PFDNative.packets.last[2]=='idle'
checks+=1
scene,window=make_scene.call
reset.call([[['option-right','900'],['option-right','-1'],['option-open','999']],[['back','']]])
scene.pbOptions
raise 'Invalid option indices mutated game settings' unless saved=={difficulty:1,volume:10} && opened==1
checks+=1
scene,window=make_scene.call
reset.call([[['option-left','0']],[['option-left','0']],[['option-left','1']],[['back','']]])
scene.pbOptions
raise 'Game lower bounds were bypassed' unless saved=={difficulty:0,volume:0}
checks+=1
scene,window=make_scene.call
reset.call([[['option-right','0']],[['back','']]], [[],[Input::RIGHT]])
scene.pbOptions
raise 'Simultaneous controller and touch changed the value twice' unless saved[:difficulty]==1
checks+=1
PFDNative.fail_publish=true
scene,window=make_scene.call
reset.call([], [[],[Input::RIGHT],[Input::BACK]])
scene.pbOptions
raise 'Failed publication blocked native settings' unless saved[:difficulty]==2 && window.visible
checks+=1
PFDNative.fail_publish=false

load_scene=PokemonLoad_Scene.new
load_window=Window_CommandPokemon.new(['Continue','Language','Options'])
load_scene.instance_variable_set(:@sprites,{'cmdwindow'=>load_window})
def load_scene.pbUpdate; @sprites['cmdwindow'].update; end
reset.call([[['choose','1']]])
raise 'Load menu did not return actual selected command' unless load_scene.pbChoose(['Continue','Language','Options'])==1
checks+=1
load_window.index=0
def load_scene.pfd_load_options(window,enabled);(@page_requests||=[])<<enabled;window.index=enabled ? 1 : 0;end
load_window.instance_variable_set(:@pfd_load_scene,load_scene)
reset.call([[['load-page','2']],[['load-page','1']],[['choose','2']]])
raise 'Opening Game options activated or remapped a native command' unless load_scene.pbChoose(['Continue','Language','Options'])==2
raise 'Load page validation or native scene routing failed' unless load_scene.instance_variable_get(:@page_requests)==[true]
raise 'Load menu was published as a generic choice prompt' unless PFDNative.packets.any?{|p|p[2]=='load'}
checks+=3
puts "#{edition}: #{checks} real message/language/options/load-loop assertions passed"
