   
import java.io.*;
import java.io.PrintWriter;
import java_cup.runtime.Symbol;
import ast.*;


public class Main {
    public static void main(String[] args) throws Exception {
        if(args.length != 2) throw new IllegalArgumentException("Expected input and output paths");
        String status;
        AstDecList ast=null;
        try (Reader reader=new FileReader(args[0])) {
            Lexer lexer=new Lexer(reader);
            try {
                ast=(AstDecList)new Parser(lexer).parse().value;
				ast.semantMe();
                status="OK";
				
				//add semantic check
            } catch(Parser.LexicalFailure e) { status="ERROR"; }            //lexical error
              catch(Parser.SyntaxFailure e) { status="ERROR("+e.line+")"; } //syntax error
			  catch(Exception e) { status="ERROR("+e+")"; }                   //semantical error
        }
        try(PrintWriter out=new PrintWriter(args[1])) {out.print(status);} 
        if(ast!=null && Boolean.getBoolean("ast.debug")) {
            new File("output").mkdirs();
            ast.printMe();
			AstGraphviz.getInstance().finalizeFile();
        }
    }
}


