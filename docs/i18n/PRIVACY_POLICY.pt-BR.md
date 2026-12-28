# Política de Privacidade — Board2Code

**Data de vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (89 Queens Head Road, Birmingham, Reino Unido)  
**Contato:** maanindersinghsidhu@gmail.com

## 1. Processamento Local
O Board2Code processa fotos de quadros, correção de perspectiva, remoção de reflexos, clusterização de tabelas e geração de código Mermaid/Markdown/CSV localmente no seu dispositivo. Os recursos principais de digitalização e arquivo Room local não exigem conta e não enviam dados para servidores externos.

## 2. Acesso à Câmera e Fotos
A permissão de câmera (`android.permission.CAMERA`) é usada apenas quando você escolhe explicitamente capturar a foto de um quadro branco. As imagens de galeria importadas permanecem no cache ou armazenamento local do aplicativo, a menos que você decida explicitamente exportá-las ou sincronizá-las.

## 3. IA Pro Opcional e Sincronização em Nuvem
Se você desbloquear o Board2Code Pro e optar por executar **Topologia IA** ou **Sincronização em Nuvem**:
- **Firebase AI Logic (Gemini 2.5 Flash):** Envia apenas a imagem retificada do quadro branco enviada para extração de topología.
- **Login opcional com Google e Cloud Firestore:** Usa autenticação isolada por locatário (`board-2-code-3yq5p`) para armazenar seus quadros sincronizados sob seu registro de usuário privado (`/users/{uid}/...`). Você pode sair ou usar o aplicativo offline a qualquer momento.

## 4. Assinaturas e Cobrança
As assinaturas no aplicativo (`board2code_pro_monthly`, `board2code_pro_yearly`) e os desbloqueios vitalícios (`board2code_pro_lifetime`) são processados exclusivamente pelo Google Play Billing. A Northfield Software LTD não coleta nem armazena detalhes de cartões de pagamento.

## 5. Exclusão de Dados e Contato
Você pode excluir quadros locais a qualquer momento no arquivo de quadros salvos ou solicitar a exclusão da conta em nuvem/dados enviando um e-mail para `maanindersinghsidhu@gmail.com`.
