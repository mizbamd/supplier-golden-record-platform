CREATE KEYSPACE IF NOT EXISTS supplier_mdm
  WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};

USE supplier_mdm;

CREATE TABLE IF NOT EXISTS supplier_golden (
  golden_id uuid PRIMARY KEY,
  legacy_supplier_id text,
  legal_name text,
  dba_name text,
  tax_id text,
  duns_number text,
  gln text,
  legal_entity_type text,
  incorporation_country text,
  sanction_screen_status text,
  w9_on_file boolean,
  remit_to_address_json text,
  ship_from_address_json text,
  payment_terms text,
  payment_currency text,
  edi_trading_partner_id text,
  ap_gl_account text,
  default_lead_time_days int,
  minimum_order_qty int,
  active_flag boolean,
  buyer_id text,
  ap_contact_email text,
  operational_status text,
  customs_broker_id text,
  import_license_ref text,
  incoterms text,
  primary_country text,
  primary_relationship_type text,
  relationship_types_json text,
  country_presence_json text,
  source_lineage_json text,
  version bigint,
  survivorship_hash text,
  last_updated timestamp
);

CREATE TABLE IF NOT EXISTS supplier_by_legacy_id (
  legacy_supplier_id text PRIMARY KEY,
  golden_id uuid
);

CREATE TABLE IF NOT EXISTS supplier_grain_xref (
  legacy_supplier_id text,
  country_code text,
  type_of_business text,
  golden_id uuid,
  source_system text,
  PRIMARY KEY ((legacy_supplier_id, country_code, type_of_business))
);

CREATE TABLE IF NOT EXISTS supplier_source_row (
  source_system text,
  legacy_supplier_id text,
  country_code text,
  type_of_business text,
  source_key text,
  raw_payload text,
  ingested_at timestamp,
  batch_id text,
  PRIMARY KEY ((source_system, legacy_supplier_id, country_code, type_of_business))
);
