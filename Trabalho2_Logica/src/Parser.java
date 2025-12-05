import java.util.*;

public class TableauMain {

    interface Expressao {
        Expressao paraNNF();
        Set<String> variaveis();
        String toString();
    }

    static class Var implements Expressao {
        String nome;
        Var(String n){ nome = n; }
        public Expressao paraNNF(){ return this; }
        public Set<String> variaveis(){ return new HashSet<>(Arrays.asList(nome)); }
        public String toString(){ return nome; }
    }

    static class Nao implements Expressao {
        Expressao e;
        Nao(Expressao e){ this.e = e; }
        public Expressao paraNNF(){
            if (e instanceof Var) return this;
            if (e instanceof Nao) return ((Nao)e).e.paraNNF();
            if (e instanceof E){
                E a = (E)e;
                return new Ou(new Nao(a.esq).paraNNF(), new Nao(a.dir).paraNNF());
            }
            if (e instanceof Ou){
                Ou o = (Ou)e;
                return new E(new Nao(o.esq).paraNNF(), new Nao(o.dir).paraNNF());
            }
            if (e instanceof Imp){
                Imp i = (Imp)e;
                return new E(i.esq.paraNNF(), new Nao(i.dir).paraNNF());
            }
            if (e instanceof Bicond){
                Bicond b = (Bicond)e;
                Expressao a = new E(b.esq.paraNNF(), new Nao(b.dir).paraNNF());
                Expressao c = new E(b.dir.paraNNF(), new Nao(b.esq).paraNNF());
                return new Ou(a.paraNNF(), c.paraNNF());
            }
            return new Nao(e.paraNNF());
        }
        public Set<String> variaveis(){ return e.variaveis(); }
        public String toString(){ return "¬(" + e + ")"; }
    }

    static class E implements Expressao {
        Expressao esq, dir;
        E(Expressao a, Expressao b){ esq = a; dir = b; }
        public Expressao paraNNF(){ return new E(esq.paraNNF(), dir.paraNNF()); }
        public Set<String> variaveis(){ Set<String> s = esq.variaveis(); s.addAll(dir.variaveis()); return s; }
        public String toString(){ return "(" + esq + " ∧ " + dir + ")"; }
    }

    static class Ou implements Expressao {
        Expressao esq, dir;
        Ou(Expressao a, Expressao b){ esq = a; dir = b; }
        public Expressao paraNNF(){ return new Ou(esq.paraNNF(), dir.paraNNF()); }
        public Set<String> variaveis(){ Set<String> s = esq.variaveis(); s.addAll(dir.variaveis()); return s; }
        public String toString(){ return "(" + esq + " ∨ " + dir + ")"; }
    }

    static class Imp implements Expressao {
        Expressao esq, dir;
        Imp(Expressao a, Expressao b){ esq = a; dir = b; }
        public Expressao paraNNF(){
            return new Ou(new Nao(esq).paraNNF(), dir.paraNNF()).paraNNF();
        }
        public Set<String> variaveis(){ Set<String> s = esq.variaveis(); s.addAll(dir.variaveis()); return s; }
        public String toString(){ return "(" + esq + " -> " + dir + ")"; }
    }

    static class Bicond implements Expressao {
        Expressao esq, dir;
        Bicond(Expressao a, Expressao b){ esq = a; dir = b; }
        public Expressao paraNNF(){
            Expressao f = new E(new Imp(esq,dir), new Imp(dir,esq));
            return f.paraNNF();
        }
        public Set<String> variaveis(){ Set<String> s = esq.variaveis(); s.addAll(dir.variaveis()); return s; }
        public String toString(){ return "(" + esq + " <-> " + dir + ")"; }
    }

    static class Parser {
        String s; int pos;
        Parser(String input){ s = input; pos = 0; }
        void esp(){ while(pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++; }
        boolean token(String t){
            esp();
            if (s.startsWith(t,pos)){ pos+=t.length(); return true; }
            return false;
        }

        Expressao parse(){
            Expressao e = iff();
            esp();
            if (pos != s.length()) throw new RuntimeException("Erro perto de: " + s.substring(pos));
            return e;
        }

        Expressao iff(){
            Expressao a = imp();
            while(true){
                if (token("<->") || token("<=>")){
                    Expressao b = imp();
                    a = new Bicond(a,b);
                } else break;
            }
            return a;
        }

        Expressao imp(){
            Expressao a = ou();
            while(true){
                if (token("->") || token("=>")){
                    Expressao b = ou();
                    a = new Imp(a,b);
                } else break;
            }
            return a;
        }

        Expressao ou(){
            Expressao a = e();
            while(true){
                if (token("|") || token("||")){
                    Expressao b = e();
                    a = new Ou(a,b);
                } else break;
            }
            return a;
        }

        Expressao e(){
            Expressao a = nao();
            while(true){
                if (token("&") || token("&&")){
                    Expressao b = nao();
                    a = new E(a,b);
                } else break;
            }
            return a;
        }

        Expressao nao(){
            if (token("~") || token("!") || token("¬")){
                return new Nao(nao());
            }
            return atomo();
        }

        Expressao atomo(){
            esp();
            if (token("(")){
                Expressao x = iff();
                esp();
                if(!token(")")) throw new RuntimeException("Faltando )");
                return x;
            }
            esp();
            if (pos < s.length() && Character.isLetter(s.charAt(pos))){
                int ini = pos;
                while(pos < s.length() && (Character.isLetterOrDigit(s.charAt(pos)) || s.charAt(pos)=='_'))
                    pos++;
                return new Var(s.substring(ini,pos));
            }
            throw new RuntimeException("Token inválido em: " + s.substring(pos));
        }
    }

    static class No {
        Set<Expressao> exp;
        Set<Expressao> usado = new HashSet<>();
        boolean fechado = false;
        No pai, esq, dir;
        No(Set<Expressao> e){ exp = e; }
    }

    static boolean contrad(Set<Expressao> e){
        Set<String> pos = new HashSet<>();
        Set<String> neg = new HashSet<>();
        for(Expressao x : e){
            if (x instanceof Var) pos.add(((Var)x).nome);
            if (x instanceof Nao && ((Nao)x).e instanceof Var) neg.add(((Var)((Nao)x).e).nome);
        }
        for(String v: pos) if(neg.contains(v)) return true;
        return false;
    }

    static boolean alpha(Expressao e){ return e instanceof E; }
    static boolean beta(Expressao e){ return e instanceof Ou; }

    static boolean expandir(No n){
        if (contrad(n.exp)){ n.fechado = true; return true; }

        Expressao alvo = null;
        for(Expressao e: n.exp) if(!n.usado.contains(e)){ alvo = e; break; }

        if (alvo == null){ n.fechado = false; return false; }
        n.usado.add(alvo);

        if (alpha(alvo)){
            E a = (E) alvo;
            n.exp.add(a.esq);
            n.exp.add(a.dir);
            return expandir(n);
        }

        if (beta(alvo)){
            Ou o = (Ou) alvo;

            Set<Expressao> e1 = new LinkedHashSet<>(n.exp);
            e1.add(o.esq);
            n.esq = new No(e1); n.esq.pai = n;

            Set<Expressao> e2 = new LinkedHashSet<>(n.exp);
            e2.add(o.dir);
            n.dir = new No(e2); n.dir.pai = n;

            boolean c1 = expandir(n.esq);
            boolean c2 = expandir(n.dir);
            n.fechado = c1 && c2;
            return n.fechado;
        }

        return expandir(n);
    }

    static No ramoAberto(No n){
        if (n.esq == null && n.dir == null){
            if (!n.fechado) return n;
            return null;
        }
        if (n.esq != null){
            No t = ramoAberto(n.esq);
            if (t != null) return t;
        }
        if (n.dir != null){
            No t = ramoAberto(n.dir);
            if (t != null) return t;
        }
        return null;
    }

    static Map<String, Boolean> gerarModelo(No n){
        Map<String, Boolean> m = new HashMap<>();
        for(Expressao e: n.exp){
            if (e instanceof Var) m.put(((Var)e).nome, true);
            if (e instanceof Nao && ((Nao)e).e instanceof Var)
                m.put(((Var)((Nao)e).e).nome, false);
        }
        return m;
    }

    public static void main(String[] args){

        if(args.length == 0){
            System.out.println("Uso: java TableauMain \"<formula>\"");
            return;
        }

        String entrada = String.join(" ", args);

        try{
            Parser p = new Parser(entrada);
            Expressao f = p.parse();
            Expressao neg = new Nao(f).paraNNF();

            Set<Expressao> inicial = new LinkedHashSet<>();
            inicial.add(neg);

            No raiz = new No(inicial);
            boolean fechado = expandir(raiz);

            System.out.println("Fórmula: " + f);

            if (fechado){
                System.out.println("A fórmula é VÁLIDA.");
            } else {
                System.out.println("A fórmula NÃO é válida.");
                No aberto = ramoAberto(raiz);
                System.out.println("Ramo aberto: " + aberto.exp);
                System.out.println("Contraexemplo: " + gerarModelo(aberto));
            }

        } catch(Exception e){
            System.out.println("Erro: " + e.getMessage());
        }
    }
}
