## Aula 15 - Dia 11.11.2026

### Sockets
São uma abstração que permite a comunicação entre processos em diferentes dispositivos através de uma rede. A API de Sockets faz parte do pacote `java.net`.

- Socket Cliente:
    - um socket cliente é usado pelo lado que inicia a comunicação
    - ele se conecta a um servidor esperando por conexões em um endereço espeficido e porta

- Socket Servidor (ServerSocket):
    - Um socket servidor espera por conexões diferentess
    - uma vez que o cliente se conecta, o socket criar outra conexão para ficar estabelcido

Servidor fica esperando um usuário fazer um solicitação

No socket quando vir um cliente e solicitar um preço por exemplo e depois vir outro, ele vai esperar o primeiro para depois aceitar a outra solitação. Ainda na aula vai ser visto thread onde funciona em parelelismo 
    - input: recebe os daods do usuário
    - output: saida de dados para fins demonstração para o usuário soliticado no input
```java
package principal;

import beans.Pessoa;
import dao.PessoaDAO;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class Principal {
    public static void main(String[] args) {
        int porta = 12345;//constante para a porta 
        
        try(ServerSocket servidorSocket = new ServerSocket(porta)){
            System.out.println("Servidor aguardando conexões na porta: " + porta);
            while(true){
                try{
                    Socket clienteSocket = servidorSocket.accept();
                    System.out.println("Conexão aceita de: " + clienteSocket.getInetAddress());
                    ObjectOutputStream out = new ObjectOutputStream(clienteSocket.getOutputStream());
                    ObjectInputStream in = new ObjectInputStream(clienteSocket.getInputStream());
                    
                    int id = in.readInt();
                    System.out.println("ID recebido: " + id);
                    
                    //simule a obtenção de uma Pessoa a partir do id
                    PessoaDAO pDAO = new PessoaDAO();
                    Pessoa p = new Pessoa();
                    out.writeObject(p);
                    
                }catch(IOException ex){
                    System.out.println("Erro ao aceitar conexão do cliente");
                 }
            }
       
        }catch(IOException ex){
            System.out.println("Erro ao criar o ServerSocket");
       }
    }
}
```

### Threads
É uma unidade de execução leve que permite que um programa execute tarefas concorrentemente.Existe dois tipos principais de threads em Java:

- Thread Principal (ou main)
    - A thread principal é a thread principal que é iniciada quando um programa Java é executado.
    - Ela é responsável por iniciar outras threads e pode executar operações simultaneamente com
essas threads secundárias.

- Threads Secundárias:
    -  Threads secundárias são criadas para executar tarefas específicas em paralelo com a thread
principal.
- Elas são úteis para realizar operações que não bloqueiam a execução do programa principal.

> É possível criar threads de duas maneiras principais: implementando a interface Runnable ou estendendo a classe Thread.