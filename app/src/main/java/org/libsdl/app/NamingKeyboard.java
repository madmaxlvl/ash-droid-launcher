package org.libsdl.app;

/** Bounded native keyboard snapshot. No Android-owned alphabet, tab or cursor. */
public final class NamingKeyboard {
    public static final String MARKER = "@PFD_NAME_0310";
    public final int tab, cursor, caret, columns, rows;
    private final String[] labels;
    private final int[][] glyphs;

    private NamingKeyboard(int tab,int cursor,int caret,int columns,int rows,String[] labels,int[][] glyphs){
        this.tab=tab;this.cursor=cursor;this.caret=caret;this.columns=columns;this.rows=rows;
        this.labels=labels;this.glyphs=glyphs;
    }
    public int tabs(){return labels.length;}
    public String label(int index){return labels[index];}
    public String key(int slot){return slot>=0&&slot<glyphs[tab].length?new String(Character.toChars(glyphs[tab][slot])):"";}
    public int spaceSlot(){for(int i=0;i<glyphs[tab].length;i++)if(glyphs[tab][i]==' ')return i;return -1;}
    public boolean padding(int slot){String key=key(slot);return key.isEmpty()||key.codePoints().allMatch(Character::isWhitespace);}
    public boolean focused(String op,String arg){
        if(op.equals("name-key"))return cursor>=0&&(arg.equals(tab+":"+cursor)||(padding(cursor)&&arg.equals(tab+":"+spaceSlot())));
        if(op.equals("name-tab"))return cursor>=-6&&cursor<=-3&&arg.equals(""+(cursor+6));
        return (op.equals("delete")&&cursor==-2)||(op.equals("done")&&cursor==-1);
    }
    public static NamingKeyboard parse(String[] fields){
        try{
            if(fields.length<15||!fields[6].equals(MARKER))return null;
            int tab=Integer.parseInt(fields[7]),cursor=Integer.parseInt(fields[8]),caret=Integer.parseInt(fields[9]);
            int columns=Integer.parseInt(fields[10]),rows=Integer.parseInt(fields[11]),count=Integer.parseInt(fields[12]);
            int min=Integer.parseInt(fields[2]),max=Integer.parseInt(fields[3]);
            if(columns<1||columns>16||rows<1||rows>8||columns*rows>128||count<1||count>4||fields.length!=13+count*2||tab<0||tab>=count||cursor<-6||cursor>=columns*rows||min<0||max<1||max<min||max>128)return null;
            int length=fields[1].codePointCount(0,fields[1].length());if(length>max||caret<0||caret>length)return null;
            String[] labels=new String[count];int[][] glyphs=new int[count][];
            for(int i=0;i<count;i++){
                labels[i]=fields[13+i*2];glyphs[i]=fields[14+i*2].codePoints().toArray();
                if(labels[i].isEmpty()||labels[i].length()>32||glyphs[i].length>columns*rows||glyphs[i].length==0)return null;
                for(int cp:glyphs[i])if(Character.isISOControl(cp))return null;
            }
            return new NamingKeyboard(tab,cursor,caret,columns,rows,labels,glyphs);
        }catch(RuntimeException invalid){return null;}
    }
}
