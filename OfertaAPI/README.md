# API de ofertas para demonstração

Este serviço local recebe ofertas de exemplo e calcula R$/km e R$/hora. Ele ainda não está conectado à 99. Os campos são uma proposta a ser adaptada à documentação oficial da parceria.

## Executar

Com Node.js 20 ou superior, entre nesta pasta e execute npm start. O serviço escuta apenas no computador local, na porta 3000.

## Rotas

| Método | Caminho | Resultado |
|---|---|---|
| GET | /health | Estado da demonstração |
| POST | /v1/offers | Recebe uma oferta em JSON e retorna os cálculos |
| GET | /v1/offers/latest | Retorna a última oferta ou 204 se não houver nenhuma |

O corpo de POST usa o formato de offer.example.json. Distâncias são em quilômetros, tempos em minutos e valores em reais. O serviço mantém apenas a última oferta em memória.

## Próxima etapa da parceria

É necessário receber da 99 a documentação do formato de oferta e da forma autorizada de entrega, incluindo o ambiente de homologação. O aplicativo Android atual ainda recebe os valores manualmente. Este protótipo não está preparado para exposição pública.
