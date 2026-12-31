# Mané Delivery

Sistema de computador para uma entrega de bebidas que atende por telefone. Quem atende preenche o cliente, escolhe os produtos e fecha o pedido na mesma tela, sem precisar do mouse.

![Novo pedido](imagens/novo-pedido.png)

![Pedidos para entregar](imagens/pedidos.png)

## Rodar

Precisa do Java 21:

```
./mvnw javafx:run
```

O banco fica num arquivo em `dados/` e já vem com produtos e pedidos de exemplo.

Para usar o PostgreSQL, crie um banco vazio e informe as variáveis antes de rodar. As tabelas são criadas sozinhas.

```
MANE_URL=jdbc:postgresql://localhost/deliverydb MANE_USUARIO=postgres MANE_SENHA=... ./mvnw javafx:run
```

Os testes rodam com `./mvnw test`.

## O que tem

- **Novo pedido:** o telefone de quem já comprou preenche o endereço, e o CEP é consultado no ViaCEP.
- **Pedidos:** lista do que falta entregar, com alterar, marcar como entregue, cancelar e PDF do pedido.
- **Produtos e cadastros:** produto, marca, categoria e forma de pagamento.
- **Relatórios:** resumo do período, produtos mais vendidos, PDF dos pedidos e lista de preços.

O preço fica guardado em cada pedido. Se o produto mudar de preço depois, os pedidos antigos continuam com o valor cobrado.

## Atalhos

`F2` novo pedido, `F3` pedidos, `F4` produtos, `F5` cadastros, `F6` relatórios. Na busca de produtos, as setas escolhem e o Enter inclui.

## Organização

| Pasta | Conteúdo |
|---|---|
| `db/util` | conexão, transação e criação das tabelas |
| `db/dals` | comandos de cada tabela |
| `db/entidades` | pedido, produto e cadastros |
| `reports` | resumo e PDFs |
| `util` | máscaras, textos e consulta do CEP |

Feito com JavaFX 21, H2 ou PostgreSQL e OpenPDF. Começou como trabalho da faculdade e foi refeito do zero.
