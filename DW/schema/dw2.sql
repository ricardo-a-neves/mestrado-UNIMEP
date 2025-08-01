set term !;


create or alter procedure sp_cria_relacoes_aux (
	tabela integer
) returns (
	referencia integer
)
as
begin
	for select distinct
			t2.id_tabela_origem
		from restricoes_origem r
		join colunas_origem c1
			on c1.id_coluna_origem = r.id_coluna1
		join tabelas_origem t1
			on t1.id_tabela_origem = c1.id_tabela_origem
		join colunas_origem c2
			on c2.id_coluna_origem = r.id_coluna2
		join tabelas_origem t2
			on t2.id_tabela_origem = c2.id_tabela_origem
		where r.tipo = 'FK' and t1.id_tabela_origem = :tabela
		into :referencia
	do
	begin
		suspend;
		for select
				referencia
			from sp_cria_relacoes_aux(:referencia)
			into :referencia
		do
			suspend;
	end
end!


create or alter procedure sp_cria_relacoes (
	id_banco integer
)
as
	declare tabela integer;
	declare referencia integer;
begin
	for select
			id_tabela_origem
		from tabelas_origem
		where id_banco = :id_banco
		into :tabela
	do
	begin
		for select distinct
				referencia
			from sp_cria_relacoes_aux(:tabela)
			into :referencia
		do
		begin
			insert into relacoes (id_tabela_origem, id_tabela_rel)
				values (:referencia, :tabela);
		end
	end
end!


create or alter procedure sp_gera_modelo (
	id_assunto integer
)
as
	declare tabela_origem1 integer;
	declare tabela_origem2 integer;
	declare fato integer;
	declare tabela_fato integer;
	declare aux integer;
	declare id_modelo integer;
	declare id_tabela_origem integer;
	declare id_coluna_origem integer;
	declare nome varchar(50);
	declare descricao varchar(100);
	declare id_coluna_origem0 integer;
	declare nome0 varchar(50);
	declare descricao0 varchar(100);
	declare tipo varchar(50);
	declare id_tabela_rel integer;
	declare id_modelo_tabela integer;
	declare id_modelo_coluna integer;
	declare id_modelo_coluna2 integer;
	declare hierarquia varchar(50);
begin
	select first 1 modtab.id_tabela_origem
	    from v_gera_modelo_tabelas modtab
	    where modtab.id_assunto = coalesce(:id_assunto, id_assunto) and
	          (select count(distinct modtab.id_tabela_origem)
	               from v_gera_modelo_tabelas modtab
	               where modtab.id_assunto = coalesce(:id_assunto, id_assunto)
	          ) =
	          (select count(distinct rel.id_tabela_origem) + 1
	               from relacoes rel
	               join v_gera_modelo_tabelas modtab2
	                   on modtab2.id_tabela_origem = rel.id_tabela_origem and
	                      modtab2.id_assunto = modtab.id_assunto
	               where rel.id_tabela_rel = modtab.id_tabela_origem
	          )
			into tabela_fato;

	delete from modelos where id_assunto is not distinct from :id_assunto;

	insert into modelos (id_modelo, id_assunto, data, hora, esquema)
		values (gen_id(gen_modelos_id, 1), :id_assunto, current_date, current_time, 'ESTRELA')
		returning id_modelo into :id_modelo;

	for select distinct
			id_tabela_origem, id_coluna_origem, nome, descricao, tipo, id_tabela_rel,
			hierarquia
		from v_gera_modelo_colunas
		where id_assunto = coalesce(:id_assunto, id_assunto)
		order by id_tabela_origem, id_coluna_origem
		into :id_tabela_origem, :id_coluna_origem, :nome, :descricao, :tipo, :id_tabela_rel,
			 :hierarquia
	do
	begin
		-- Verifica se a tabela possui uma tabela relacionada.
		if (id_tabela_rel is not null) then
		begin
			aux = 0;
			select first 1 id_modelo_tabela, 1
				from modelos_tabelas
				where id_modelo = :id_modelo and
					  id_tabela_origem = :id_tabela_rel
				into :id_modelo_tabela, :aux;

			nome0 = nome;
			descricao0 = descricao;
			id_coluna_origem0 = id_coluna_origem;

			if (aux = 0) then
			begin
				-- Inclui a tabela relacionada no modelo.
				select nome, descricao
					from tabelas_origem
					where id_tabela_origem = :id_tabela_rel
					into :nome, :descricao;

				id_modelo_tabela = null;
				if (:hierarquia is not null) then
				begin
					select id_modelo_tabela
						from modelos_tabelas
						where id_modelo = :id_modelo and tipo = 'H' and
							  nome = :hierarquia
						into :id_modelo_tabela;
				end

				if (:id_modelo_tabela is null) then
				begin
					insert into modelos_tabelas
						(id_modelo_tabela, id_modelo, nome, descricao, tipo, id_tabela_origem)
						values (gen_id(gen_modelos_tabelas_id, 1), :id_modelo,
								coalesce(:hierarquia, :nome), :descricao,
								iif(:hierarquia is null, 'D', 'H'),
								iif(:hierarquia is null, :id_tabela_rel, null))
						returning id_modelo_tabela into :id_modelo_tabela;
				end

				-- Inclui a chave primaria da tabela original.
				select
					c1.id_tabela_origem,
					r.id_coluna1,
					c1.nome,
					c1.descricao,
					1
				from restricoes_origem r
				left join colunas_origem c1
					on c1.id_coluna_origem = r.id_coluna1
				left join colunas_origem c2
					on c2.id_coluna_origem = r.id_coluna2
				where c1.id_tabela_origem = :id_tabela_rel and
					  r.tipo = 'PK'
				into :tabela_origem1, :id_coluna_origem, :nome, :descricao, :aux;

				if (aux = 1) then
				begin
					insert into modelos_colunas
						(id_modelo_coluna, id_modelo_tabela, nome, descricao, id_coluna_origem)
						values (gen_id(gen_modelos_colunas_id, 1), :id_modelo_tabela, :nome,
								:descricao, :id_coluna_origem);
				end
			end

			-- Inclui a coluna no modelo exceto chave primária e estrangeira.
			aux = 0;

			select first 1 1
				from restricoes_origem r
				where r.id_coluna1 = :id_coluna_origem0
				into :aux;

			if (aux = 0) then
			begin
				insert into modelos_colunas
					(id_modelo_coluna, id_modelo_tabela, nome, descricao, id_coluna_origem)
					values (gen_id(gen_modelos_colunas_id, 1), :id_modelo_tabela, :nome0,
							:descricao0, :id_coluna_origem0);
			end
		end
		else
		begin
			aux = 0;
			select first 1 1
				from modelos_tabelas
				where id_modelo = :id_modelo and
					  id_tabela_origem = :id_tabela_origem
				into aux;

			if (aux = 0) then
			begin
				select nome, descricao
					from tabelas_origem
					where id_tabela_origem = :id_tabela_origem
					into :nome0, :descricao0;

				id_modelo_tabela = null;
				if (:hierarquia is not null) then
				begin
					select id_modelo_tabela
						from modelos_tabelas
						where id_modelo = :id_modelo and tipo = 'H' and
							  nome = :hierarquia
						into :id_modelo_tabela;
				end

				if (:id_modelo_tabela is null) then
				begin
					insert into modelos_tabelas
						(id_modelo_tabela, id_modelo, nome, descricao, tipo, id_tabela_origem)
						values (gen_id(gen_modelos_tabelas_id, 1), :id_modelo,
								coalesce(:hierarquia, :nome0), :descricao0,
								iif(:hierarquia is null, iif(:id_tabela_origem = :tabela_fato, 'F', 'D'), 'H'),
								iif(:hierarquia is null, :id_tabela_origem, null))
						returning id_modelo_tabela into :id_modelo_tabela;
				end

				-- Inclui a chave primaria da tabela original.
				if (id_tabela_origem <> tabela_fato) then
				begin
					insert into modelos_colunas
						(id_modelo_coluna, id_modelo_tabela, nome, descricao, id_coluna_origem)
                        select
                            gen_id(gen_modelos_colunas_id, 1),
                            :id_modelo_tabela,
                            c1.nome,
                            c1.descricao,
                            :id_coluna_origem
                        from restricoes_origem r
                        join colunas_origem c1
                            on c1.id_coluna_origem = r.id_coluna1
                        where c1.id_tabela_origem = :id_tabela_origem and
                              r.tipo = 'PK';
				end
			end

			-- Se for a tabela fato e a coluna for do tipo Data não inclui no modelo
			-- porque se trata de coluna da dimensão tempo.
			if (not (id_tabela_origem = tabela_fato and tipo = 'DATE')) then
			begin
				-- Inclui a coluna no modelo exceto a chave estrageira.
				aux = 0;

				select first 1 1
					from restricoes_origem r
					where r.id_coluna1 = :id_coluna_origem
					into :aux;

				if (aux = 0) then
				begin
                    if (:hierarquia is not null) then
                    begin
                        id_modelo_tabela = null;
                        select id_modelo_tabela
                            from modelos_tabelas
                            where id_modelo = :id_modelo and tipo = 'H' and
                                  nome = :hierarquia
                            into :id_modelo_tabela;

                        if (:id_modelo_tabela is null) then
                        begin
                            insert into modelos_tabelas
                                (id_modelo_tabela, id_modelo, nome, descricao, tipo, id_tabela_origem)
                                values (gen_id(gen_modelos_tabelas_id, 1), :id_modelo,
                                        coalesce(:hierarquia, :nome), :descricao,
                                        'H', null)
                                returning id_modelo_tabela into :id_modelo_tabela;
                        end
                    end

					insert into modelos_colunas
						(id_modelo_coluna, id_modelo_tabela, nome, descricao, id_coluna_origem)
						values (gen_id(gen_modelos_colunas_id, 1), :id_modelo_tabela, :nome,
								:descricao, :id_coluna_origem);
				end
			end
		end
	end

	-- Gera a dimensão tempo
	insert into modelos_tabelas
		(id_modelo_tabela, id_modelo, nome, descricao, tipo)
		values (gen_id(gen_modelos_tabelas_id, 1), :id_modelo,
				'TEMPO', 'DIMENSÃO TEMPO', 'T')
		returning id_modelo_tabela into :id_modelo_tabela;

	for select distinct ft.descricao
		from assistente a
		join assistente_fatores_tempo aft
			on aft.id_assistente = a.id_assistente
		join fatores_tempo ft
			on ft.id_fator_tempo = aft.id_fator_tempo
		where a.id_assunto = coalesce(:id_assunto, id_assunto)
		into :descricao
	do
	begin
		insert into modelos_colunas
			(id_modelo_coluna, id_modelo_tabela, nome, descricao)
			values (gen_id(gen_modelos_colunas_id, 1), :id_modelo_tabela,
					:descricao, :descricao);
	end

	-- Inclui uma chave primária para cada tabela.
	for select
			id_modelo_tabela, nome, descricao
		from modelos_tabelas
		where id_modelo = :id_modelo and
			  (id_tabela_origem <> :tabela_fato or
			   id_tabela_origem is null)
		into :id_modelo_tabela, :nome, :descricao
	do
	begin
		-- Inclui a coluna da chave primária.
		insert into modelos_colunas
			(id_modelo_coluna, id_modelo_tabela, nome, descricao)
			values (gen_id(gen_modelos_colunas_id, 1), :id_modelo_tabela,
					'PK_' || :nome, 'CHAVE PRIMÁRIA')
			returning id_modelo_coluna into :id_modelo_coluna;

		-- Inclui a restrição da chave primária.
		insert into modelos_restricoes
			(id_modelo_restricao, id_modelo, id_coluna1, tipo)
			values (gen_id(gen_modelos_restricoes_id, 1), :id_modelo,
					:id_modelo_coluna, 'PK');

		-- Inclui uma chave estrangeira na tabela Fato para cada dimensão criada.
		if (tabela_fato is not null) then
		begin
			select id_modelo_tabela
				from modelos_tabelas
				where id_modelo = :id_modelo and
					  id_tabela_origem = :tabela_fato
				into :id_modelo_tabela;

			if (id_modelo_tabela is not null) then
			begin
				insert into modelos_colunas
					(id_modelo_coluna, id_modelo_tabela, nome, descricao)
					values (gen_id(gen_modelos_colunas_id, 1),
							:id_modelo_tabela, 'PK_' || :nome, :descricao)
					returning id_modelo_coluna into :id_modelo_coluna2;
	
				-- Inclui a restrição para a chave estrangeira.
				insert into modelos_restricoes
					(id_modelo_restricao, id_modelo, id_coluna1, id_coluna2, tipo)
					values (gen_id(gen_modelos_restricoes_id, 1), :id_modelo,
							:id_modelo_coluna2, :id_modelo_coluna, 'FK');
			end
		end
	end
end!


create or alter procedure sp_get_requisitos (
	assunto integer
) returns (
	requisitos varchar(10000)
)
as
	declare requisito varchar(500);
begin
	requisitos = '';

	for select requisito
		from assistente
		where id_assunto = coalesce(:assunto, id_assunto)
		into requisito
	do
	begin
		if (octet_length(requisitos) <> 0) then
			requisitos = requisitos || '
';

		requisitos = requisitos || requisito;
	end

	suspend;
end!


set term ;!
