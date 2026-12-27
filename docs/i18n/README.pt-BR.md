# Board2Code: Quadros OCR

Converta fluxogramas, ERDs e tabelas desenhados à mão em quadros brancos em **Mermaid.js**, **Markdown**, **CSV RFC-4180** e **PlantUML** diretamente de um painel duplo de área de transferência.

## Principais Recursos

- **Dewarping de Perspectiva Homográfica de 4 Pontos**: Tela Compose interativa com retículas de canto magnéticas e retificação de pixels com remoção adaptativa de reflexos.
- **OCR Offline e Clusterização de Tabelas**: Clusterização de blocos de texto ML Kit no dispositivo, detector de interseção de linhas de grade e validação de sintaxe determinística sem necessidade de cadastro obrigatório.
- **Editor Visual e de Código de Painel Duplo**: Editor ao vivo com realce de sintaxe `JetBrains Mono` ao lado de um editor rápido integrado de nós, arestas e células de tabela.
- **IA Pro e Sincronización de Workspace**: Analisador de topología multimodal Gemini 2.5 Flash, login opcional do Google com escopo de locatário + sincronização com Cloud Firestore, exportação ZIP em lote e relatórios PDF de revisão de arquitetura renderizados.
- **Integração Nativa com Android**: Atalhos de aplicativo (`Escanear quadro`, `Escanear tabela`), bloco de configurações rápidas, destino de compartilhamento de imagem recebida e widget de tela inicial Jetpack Glance.

## Compilar e Verificar

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```

## Privacidade e Suporte

Publicado por **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`). Consulte [PRIVACY_POLICY.pt-BR.md](PRIVACY_POLICY.pt-BR.md).
