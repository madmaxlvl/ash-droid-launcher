package org.libsdl.app;
/** Cancels through real game loops. Forced choices and active battle turns stay locked. */
public final class MenuNavigation {
  private MenuNavigation(){}
  public static boolean battle(String mode){return mode.equals("battle")||mode.equals("moves")||mode.equals("targets")||mode.equals("battle_wait");}
  public static boolean root(DsMenuState state){return state.mode.equals("field")||state.mode.equals("battle");}
  public static boolean canBack(DsMenuState state) {
    switch(state.mode){
      case "menu": case "party": case "bag": case "choices": case "settings": case "moves": case "targets": return true;
      case "prompt":return state.number(2,0)==1;
      case "name":return state.number(2,1)==0;
      case "battle":return state.number(2,0)==1;
      default:return false;
    }
  }
}
