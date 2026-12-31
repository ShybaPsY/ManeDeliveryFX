insert into categoria (cat_nome) values ('Refrigerante'), ('Cerveja'), ('Destilado'), ('Água e suco');
insert into marca (mar_nome) values ('Serra Azul'), ('Bela Vista'), ('Três Barras'), ('Do Vale');
insert into tipo_pagamento (tpg_nome) values ('Pix'), ('Dinheiro'), ('Cartão de débito'), ('Cartão de crédito');
insert into produto (pro_nome, pro_preco, pro_volume, cat_id, mar_id) values
    ('Cola lata', 5.00, 350, 1, 1),
    ('Cola garrafa', 11.50, 2000, 1, 1),
    ('Guaraná lata', 4.50, 350, 1, 2),
    ('Guaraná garrafa', 9.90, 2000, 1, 2),
    ('Pilsen lata', 4.20, 350, 2, 3),
    ('Pilsen garrafa', 12.00, 600, 2, 3),
    ('Long neck', 8.50, 330, 2, 2),
    ('Puro malte lata', 5.80, 350, 2, 1),
    ('Vodka', 34.90, 1000, 3, 3),
    ('Cachaça', 28.00, 700, 3, 4),
    ('Água sem gás', 3.00, 500, 4, 4),
    ('Suco de uva', 16.50, 1500, 4, 4);
insert into pedido (ped_data, ped_clinome, ped_clifone, ped_cep, ped_local, ped_numero_res, ped_total, ped_entregue, tpg_id) values
    (current_date - 2, 'Helena Duarte', '(18) 90000-0101', '19010-000', 'Rua das Palmeiras, Centro, Presidente Prudente/SP', '120', 61.40, true, 1),
    (current_date - 1, 'Rui Tavares', '(18) 90000-0102', '19020-000', 'Avenida do Parque, Vila Nova, Presidente Prudente/SP', '45 fundos', 43.90, true, 2),
    (current_date, 'Bianca Lopes', '(18) 90000-0103', '19030-000', 'Rua dos Ipês, Jardim Paulista, Presidente Prudente/SP', '900 ap 12', 57.50, false, 4),
    (current_date, 'Seu Antenor', '(18) 90000-0104', '19040-000', 'Rua da Estação, Vila Operária, Presidente Prudente/SP', '8', 36.00, false, 2);
insert into item (ped_id, pro_id, it_quant, it_preco) values
    (1, 5, 12, 4.20), (1, 1, 1, 5.00), (1, 11, 2, 3.00),
    (2, 9, 1, 34.90), (2, 11, 3, 3.00),
    (3, 7, 5, 8.50), (3, 1, 3, 5.00),
    (4, 6, 3, 12.00);
