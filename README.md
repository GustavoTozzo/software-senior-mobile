# MedSafe Senior (nome temporário) - Aplicativo Mobile (Android)

Aplicativo nativo para Android desenvolvido em **Kotlin com Jetpack Compose**, focado na usabilidade, acessibilidade e controle rigoroso de rotinas medicamentosas para a população idosa.

## Sobre o Projeto e Proposta de Valor
O *MedSafe Senior* resolve problemas críticos de adesão terapêutica na terceira idade. O aplicativo foi desenhado para facilitar a rotina de idosos e tranquilizar familiares/cuidadores através de uma interface simplificada (alto contraste, botões grandes e fontes legíveis) e recursos nativos inteligentes.

## Stack Tecnológica & UI/UX
* **Linguagem:** Kotlin
* **Framework UI:** Jetpack Compose (UI declarativa moderna para Android)
* **Comunicação HTTP:** Retrofit + OkHttp para consumo da API Backend (Spring Boot)
* **Recursos Nativos:** Câmera (CameraX + ML Kit, para leitura de código de barras), alarmes locais (AlarmManager) e Intents para chamadas de emergência (SAMU 192 e Polícia 190) e WhatsApp.

## Principais Funcionalidades do App
1. **Dashboard Diário:** Lista visual clara dos medicamentos que devem ser tomados no dia.
2. **Scanner de Código de Barras:** Facilidade no cadastro de novos remédios utilizando a câmera do celular.
3. **Catálogo da Farmácia Popular:** Ao ler ou digitar o código da caixa, o cadastro já vem com nome, marca e quantidade da caixa.
4. **Aba Remédios:** Todos os remédios do usuário em uma lista, com aviso do que está acabando e opções de editar e remover.
5. **Sistema de Alertas e Notificações:** Alarmes programados para evitar o esquecimento de doses.
6. **Calendário de Adesão:** Para cada remédio, um calendário mensal colorido mostra os dias em que o tratamento foi seguido.
7. **Controle de Estoque Preditivo:** Alerta visual quando o medicamento está acabando, com botão de direcionamento rápido para o WhatsApp da farmácia cadastrada.
8. **Cronograma de Farmácia Popular:** Lembretes de prazos para liberação de novos medicamentos.
9. **Rede de Apoio e Emergência:** Botões de acesso rápido para o SAMU 192, a Polícia 190 e contatos de familiares/farmácias.

## Estado atual (Entregas 4, 5, 6 e entrega final)
* Login e cadastro reais (JWT), sessão guardada no aparelho; token expirado leva de volta ao login.
* Dashboard com as doses do dia vindas da API e botões **Tomei** / **Pular**.
* **Estoque preditivo:** o aviso mostra quantos dias o estoque dura no ritmo das doses ("Dá para 4 dias"), oferece **Pedir na farmácia (WhatsApp)** com a mensagem já escrita e **Já comprei** para somar as unidades compradas.
* Cadastro de medicamento com **leitura de código de barras** pela câmera (CameraX + ML Kit) ou digitação, estoque, frequência e horários.
* **Catálogo da Farmácia Popular:** ao ler ou digitar o código de barras da caixa, o app consulta a API (`/api/catalogo-medicamentos/{codigo}`) e preenche o nome, com a marca quando se sabe, e a quantidade de comprimidos da caixa. O catálogo tem 657 códigos da lista oficial do Ministério da Saúde, com marca e quantidade completadas pela lista da CMED/Anvisa. Se o código não está na lista, ou a consulta falha, o app avisa e a pessoa digita o nome. O cadastro continua funcionando normalmente.
* Aba **Remédios** (barra inferior): lista todos os remédios cadastrados, com os dias de estoque restantes, os horários e o destaque do que está acabando. Cada cartão tem **Editar** e **Remover**; remover pede confirmação e apaga também o histórico de doses e os avisos daquele remédio.
* **Editar remédio:** abre a mesma tela do cadastro já preenchida; ao voltar para a lista, os alarmes do celular são refeitos com os novos horários.
* Tela de **Histórico** com filtros Hoje / Semana / Mês, agrupado por dia, e a visão **Por remédio**.
* **Calendário de adesão:** na visão Por remédio, o botão **Ver calendário** abre o mês do remédio escolhido, com navegação entre meses. Cada dia aparece em **verde** (tomou todas as doses), **amarelo** (tomou parte) ou **vermelho** (não tomou); um resumo mostra quantos dias de cada tipo o mês teve, e tocar em um dia mostra uma frase como "tomou 1 de 2 doses". A situação de cada dia é calculada pela API, e a hora de referência vem do aparelho, por causa do fuso horário.
* **Lembretes na hora de cada remédio**: alarmes exatos (AlarmManager) com notificação, reagendados após reiniciar o celular e funcionando sem internet.
* Tela de **Contatos**: farmácias (uma delas **preferida**, que recebe o pedido de reposição) e familiares/cuidadores, cada um com **Ligar** (abre o discador, sem permissão de ligação) e **WhatsApp**.
* **Botões de emergência** (SAMU 192 e Polícia 190) no topo do Dashboard e dos Contatos: abrem o discador com o número pronto e a pessoa confirma a chamada.
* **Farmácia Popular:** o remédio pode ser marcado como retirado na Farmácia Popular (data da última retirada e prazo de 30, 60 ou 90 dias). O Dashboard mostra "Libera em 3 dias (25/11)" e o botão **Já retirei** registra a retirada e soma as unidades ao estoque; uma notificação avisa às 9h do dia da liberação.
* **Ajustes:** tema (igual ao celular, claro, escuro ou alto contraste), tamanho do texto (normal, grande, muito grande) e liga/desliga dos lembretes de remédio e da Farmácia Popular.
* **Acessibilidade:** compatível com TalkBack (cabeçalhos, cartões lidos de uma vez, botões com descrição completa; no calendário, cada dia tem uma descrição em texto, além da cor), áreas de toque de 48 dp e layout que quebra linha em vez de cortar o texto com a fonte do sistema em 200%. Os botões das telas respeitam as barras de navegação do Android, tanto nos botões quanto nos gestos.

## Estrutura do Projeto
Projeto Android (Gradle + Kotlin DSL + version catalog) com Jetpack Compose, em `app/src/main/java/com/medsafe/mobile/`:
* `data/` — Retrofit/OkHttp (`api/`), repositório único de acesso à API, sessão (token) e tratamento de erros.
* `model/` — modelos de tela (medicamento, dose, farmácia, contato, sessão) e a lógica pura, sem dependência do Android: telefones/WhatsApp (`Telefones`), textos de estoque (`Estoque`), preenchimento pelo catálogo (`Catalogo`), montagem e textos do calendário (`Calendario`) e prazos da Farmácia Popular (`FarmaciaPopular`).
* `ui/screens/` — Login, Dashboard, Remédios, Cadastro/Edição de Medicamento, Histórico, Calendário do Remédio, Contatos e Ajustes; `ui/viewmodel/` — estado de cada tela; `ui/components/` — componentes compartilhados; `ui/scanner/` — leitor de código de barras; `ui/theme/` — paleta de alto contraste e tipografia ampliada.
* `alarmes/` — agendamento dos lembretes de remédio e de retirada, notificações (um canal para cada tipo) e reagendamento após o boot.

## Como rodar
1. Suba o backend (veja o README do `software-senior-backend`; o jeito mais rápido não exige instalar PostgreSQL).
2. Abra esta pasta no Android Studio e aguarde o Gradle Sync, ou use o wrapper: `./gradlew installDebug`.
3. O app aponta, por padrão, para `http://10.0.2.2:8080/` (o localhost da máquina visto pelo emulador). Em um celular físico, informe o IP da máquina na rede: `./gradlew installDebug -PapiBaseUrl=http://192.168.0.10:8080/`.

O tráfego HTTP sem TLS é permitido **apenas** no build de debug (`app/src/debug`); o build de release exige HTTPS.

## Testes
* **Unitários** (JVM, rápidos; 56 testes): `./gradlew testDebugUnitTest` — testes unitários da lógica pura (cálculo do próximo horário do alarme, períodos do histórico, mapeamento de resultados, telefones e links do WhatsApp, textos e pedido de reposição do estoque, regras do catálogo e montagem e textos do calendário).
* **Instrumentados** (precisam de um emulador ou celular Android ligado; 17 testes): `./gradlew connectedDebugAndroidTest`. Cobrem a leitura de códigos de barras EAN-13 pelo mesmo leitor do scanner (imagens desenhadas no teste), o caminho real dos avisos (o agendador, o receiver disparado como o AlarmManager faria e a notificação que aparece) e as telas de Login e Ajustes em Compose.
* **CI:** o GitHub Actions compila o app, roda os testes unitários e guarda o APK de debug a cada push (`.github/workflows/ci.yml`).

Observação: o app é nativo Android e não roda em iPhone. Para testar sem um aparelho Android use o emulador do Android Studio.
