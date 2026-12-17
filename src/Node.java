package ast;
import java.util.*;
import java.io.*;

//the old cup node

public final class Node {
    public enum Kind { PROGRAM, TYPE, VAR_DEC, FUNC_DEC, PARAMS, PARAM, BLOCK, CLASS_DEC, BASE, FIELDS, ARRAY_TYPE, INT, NIL, STRING, BINARY, NEW_OBJECT, NEW_ARRAY, CALL, METHOD_CALL, ARGS, VAR, FIELD, INDEX, ASSIGN, RETURN, IF, WHILE, CALL_STMT }
    public final Kind kind;
    public final int line;
    public final Object value;
    public final List<Node> children;
    private Node(Kind kind, int line, Object value, List<Node> children) {
        this.kind=kind; this.line=line; this.value=value;
        this.children=Collections.unmodifiableList(new ArrayList<Node>(children));
    }
    public static Node of(Kind k,int line,Object value,Node... children) {return new Node(k,line,value,Arrays.asList(children));}
    public static ArrayList<Node> list(Node n) {ArrayList<Node> l=new ArrayList<Node>(); l.add(n); return l;}
    public static ArrayList<Node> append(ArrayList<Node> l,Node n) {l.add(n);return l;}
    public static Node group(Kind k,ArrayList<Node> l) {return new Node(k,l.isEmpty()?0:l.get(0).line,null,l);}
    private int emit(PrintWriter out,int[] next) {
        int id=next[0]++;
        String label=kind+(value==null?"":" "+value)+" ("+line+")";
        out.println("n"+id+" [label=\""+label.replace("\\","\\\\").replace("\"","\\\"")+"\"];");
        for(Node child:children) {int c=child.emit(out,next);out.println("n"+id+" -> n"+c+";");}
        return id;
    }
    public void printMe(PrintWriter out) {out.println("digraph AST {\ngraph [ordering=out];");emit(out,new int[]{0});out.println("}");}
}
