grammar ConfigLang;
program: statement* EOF;

statement
    : constDecl
    | dict
    ;

constDecl: CONST IDENTIFIER ASSIGN value SEMICOLON;
dict: AT LBRACE dictItem* RBRACE;
dictItem: IDENTIFIER ASSIGN value SEMICOLON;

value
    : NUMBER
    | dict
    | CONST_REF
    ;


CONST: 'const';
CONST_REF: '$' IDENTIFIER '$';
IDENTIFIER: [a-zA-Z_][a-zA-Z0-9_]*;
NUMBER: [0-9]+'.'[0-9]+;
ASSIGN: '=';
SEMICOLON: ';';
LBRACE: '{';
RBRACE: '}';

COMMENT: 'С' ~[\r\n]* -> skip;
WS: [ \t\r\n]+ -> skip;

AT: '@';