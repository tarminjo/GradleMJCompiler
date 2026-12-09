
package rs.ac.bg.etf.pp1;

import java_cup.runtime.Symbol;

%%


%{
	// ukljucivanje informacije o poziciji tokena
	private Symbol new_symbol(int type){
		return new Symbol(type, yyline+1, yycolumn);
	}

	// ukljucivanje informacije o poziciji tokena
	private Symbol new_symbol(int type, Object value){
		return new Symbol(type, yyline+1, yycolumn, value);
	}



%}

%cup
%line
%column

%xstate COMMENT

%eofval{
	return new_symbol(sym.EOF);
%eofval}

%%

" "		{ }
"\b"	{ }
"\t"	{ }
"\r\n"	{ }
"\f"	{ }

"program"	{ return new_symbol(sym.PROG, yytext()); }
"print"		{ return new_symbol(sym.PRINT, yytext()); }
"return"	{ return new_symbol(sym.RETURN, yytext()); }
"void"		{ return new_symbol(sym.VOID, yytext()); }
"const"		{ return new_symbol(sym.CONST, yytext()); }
"new"		{ return new_symbol(sym.NEW, yytext()); }
"read"		{ return new_symbol(sym.READ, yytext()); }
"break"		{ return new_symbol(sym.BREAK, yytext()); }
"if"		{ return new_symbol(sym.IF, yytext()); }
"else"		{ return new_symbol(sym.ELSE, yytext()); }
"continue"	{ return new_symbol(sym.CONTINUE, yytext()); }
"for"		{ return new_symbol(sym.FOR, yytext()); }


"+"			{ return new_symbol(sym.PLUS, yytext()); }
"++"		{ return new_symbol(sym.INC, yytext()); }
"="			{ return new_symbol(sym.ASSIGN, yytext()); }
"-"			{ return new_symbol(sym.MINUS, yytext()); }
"--"		{ return new_symbol(sym.DECR, yytext()); }
"*"			{ return new_symbol(sym.MULT, yytext()); }
"/"			{ return new_symbol(sym.DIV, yytext()); }
"%"			{ return new_symbol(sym.MOD, yytext()); }
"=="		{ return new_symbol(sym.EQUAL, yytext()); }
"!="		{ return new_symbol(sym.NOTEQUAL, yytext()); }
">"			{ return new_symbol(sym.GREATER, yytext()); }
">="		{ return new_symbol(sym.GREATEREQUAL, yytext()); }
"<"			{ return new_symbol(sym.LESS, yytext()); }
"<="		{ return new_symbol(sym.LESSEQUAL, yytext()); }
"&&"		{ return new_symbol(sym.LOGAND, yytext()); }
"||"		{ return new_symbol(sym.LOGOR, yytext()); }
"?"			{ return new_symbol(sym.QUESTION, yytext()); }
"=>"		{ return new_symbol(sym.ARROW, yytext()); }


";"			{ return new_symbol(sym.SEMI, yytext()); }
":"			{ return new_symbol(sym.COLON, yytext()); }
","			{ return new_symbol(sym.COMMA, yytext()); }
"."			{ return new_symbol(sym.DOT, yytext()); }
"("			{ return new_symbol(sym.LPAREN, yytext()); }
")"			{ return new_symbol(sym.RPAREN, yytext()); }
"{"			{ return new_symbol(sym.LBRACE, yytext()); }
"}"			{ return new_symbol(sym.RBRACE, yytext()); }
"["			{ return new_symbol(sym.LSQBRACKET, yytext()); }
"]"			{ return new_symbol(sym.RSQBRACKET, yytext()); }


"//" 				{ yybegin(COMMENT); }
<COMMENT> . 		{ yybegin(COMMENT); }
<COMMENT> "\r\n" 	{ yybegin(YYINITIAL); }


[0-9]+							{ return new_symbol(sym.NUMBER, Integer.parseInt(yytext())); }
"'"."'" 						{ return new_symbol(sym.CHARACTER, yytext().charAt(1)); }
("true"|"false")				{ return new_symbol(sym.BOOL, yytext().equals("true")? 1 : 0); }
([a-z]|[A-Z])[a-z|A-Z|0-9|_]*	{ return new_symbol(sym.IDENT, yytext()); }


. 								{ System.err.println("Leksicka greska ("+yytext()+") u liniji"+(yyline+1)); }

