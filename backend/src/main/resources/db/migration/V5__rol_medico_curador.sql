-- =============================================================================
-- V5: el rol MEDICO_SUPERVISOR pasa a llamarse MEDICO_CURADOR
-- =============================================================================
-- La función de revisar y aprobar el contenido clínico se llama ahora
-- curaduría. Se cambia el rol de las cuentas existentes y la restricción que
-- limita los valores de la columna. La restricción se busca por su definición
-- y no por su nombre, porque las bases creadas antes de Flyway pueden tenerla
-- con otro nombre.
-- =============================================================================

do $$
declare
    restriccion record;
begin
    for restriccion in
        select con.conname
        from pg_constraint con
        join pg_class tabla on tabla.oid = con.conrelid
        where tabla.relname = 'usuario'
          and con.contype = 'c'
          and pg_get_constraintdef(con.oid) like '%MEDICO_SUPERVISOR%'
    loop
        execute format('alter table usuario drop constraint %I', restriccion.conname);
    end loop;
end
$$;

update usuario set rol = 'MEDICO_CURADOR' where rol = 'MEDICO_SUPERVISOR';

alter table usuario
    add constraint ck_usuario_rol
        check (rol in ('PADRE', 'MEDICO', 'MEDICO_CURADOR'));
