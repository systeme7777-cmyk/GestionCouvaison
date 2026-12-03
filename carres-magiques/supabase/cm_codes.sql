-- Carrés Magiques : activation à usage unique (projet Supabase « Gestion Couvaison »).
-- Les codes ne sont jamais stockés : seulement sha256("GIGABYTES-ANSAR|used|v1|" + code sans tirets).
create table if not exists public.cm_codes (
  id text primary key check (length(id) = 64),
  used_at timestamptz,
  device text
);
alter table public.cm_codes enable row level security;
revoke all on table public.cm_codes from anon, authenticated;

create or replace function public.cm_activer(p_id text, p_device text)
returns text language plpgsql security definer set search_path = public as $$
declare r public.cm_codes%rowtype; d text := left(coalesce(p_device, ''), 64);
begin
  if p_id is null or length(p_id) <> 64 then return 'invalide'; end if;
  select * into r from public.cm_codes where id = p_id for update;
  if not found then return 'invalide'; end if;
  if r.used_at is null then update public.cm_codes set used_at = now(), device = d where id = p_id; return 'ok'; end if;
  if d <> '' and r.device = d then return 'ok'; end if;
  return 'deja';
end; $$;
revoke execute on function public.cm_activer(text, text) from public, authenticated;
grant execute on function public.cm_activer(text, text) to anon;

-- ===== Freemium : téléphones débloqués après paiement =====
-- cm_licences(device = identifiant court de 8 caractères affiché par l'application)
-- cm_config('pin_vendeur_sha256') = sha256('CMV|' || PIN vendeur) — le PIN lui-même n'est stocké nulle part.
-- cm_statut(p_device) → booléen ; cm_vendeur_activer(p_pin, p_device) → 'ok' | 'pin' | 'format' ;
-- cm_code_licence(p_id, p_device_long, p_device) → active un code et enregistre le téléphone.
-- (voir la migration « cm_licences_freemium » appliquée sur le projet Gestion Couvaison)
