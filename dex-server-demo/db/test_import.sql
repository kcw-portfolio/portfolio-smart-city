INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m', 'LwM2M', 'All of LwM2M Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/access', 'LwM2M Device Access', 'Access LwM2M Device Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/access') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/access/advanced', 'Lwm2m Advanced Device Access', 'Advanced Access LwM2M Device Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/access/advanced') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/define', 'LwM2M Definition', 'All of LwM2M Definition Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/define') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/define/delete', 'LwM2M Definition Delete', 'Delete LwM2M Definition Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/define/delete') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/define/read', 'LwM2M Definition Read', 'Read LwM2M Definition Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/define/read') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/device', 'LwM2M Device', 'All of LwM2M Device Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/device') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/device/delete', 'LwM2M Device Delete', 'Delete LwM2M Device Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/device/delete') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/device/read', 'LwM2M Device Read', 'Read LwM2M Device Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/device/read') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/perference', 'Lwm2m Preference', 'All of LwM2M Preference Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/perference') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/permission', 'LwM2M Access Permission', 'All of LwM2M Access Permission Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/permission') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/permission/delete', 'LwM2M Access Permission Delete', 'Delete LwM2M Access Permission Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/permission/delete') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/permission/read', 'LwM2M Access Permission Read', 'Read LwM2M Access Permission Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/permission/read') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'user', 'User', 'All of User Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='user') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'user/account', 'User Account', 'All of User Account Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='user/account') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'user/account/delete', 'User Account Delete', 'Delete User Account Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='user/account/delete') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'user/account/read', 'User Account Read', 'Read User Account Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='user/account/read') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'user/account/user', 'User Account', 'All of User Account Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='user/account/user') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'user/level', 'User Levels', 'All of User Level Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='user/level') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'user/level/delete', 'User Level Detele', 'Delete User Level Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='user/level/delete') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'user/level/read', 'User Level Read', 'Read User Level Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='user/level/read') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'user/permission', 'User Permission', 'All of User Permission Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='user/permission') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'user/permission/delete', 'User Permission Delete', 'Delete User Permission Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='user/permission/delete') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'user/permission/read', 'User Permission Read', 'Read User Permission Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='user/permission/read') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'hierarchy/item', 'Layer Item', 'All of Layer Item Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='hierarchy/item') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'hierarchy/title/delete', 'Layer Title Delete', 'Delete Layer Title Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='hierarchy/title/delete') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'hierarchy/title/write', 'Layer Title Write', 'Create and Update Layer Title Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='hierarchy/title/write') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'hierarchy/group', 'Layer Group', 'All of Layer Group Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='hierarchy/group') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'hierarchy', 'Layer', 'All of Layer Conditon',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='hierarchy') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'hierarchy/item/delete', 'Layer Item Delete', 'Delete Layer Item Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='hierarchy/item/delete') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'hierarchy/group/delete', 'Layer Group Delete', 'Delete Layer Group Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='hierarchy/group/delete') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'hierarchy/group/write', 'Layer Group Write', 'Create and Update Layer Group',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='hierarchy/group/write') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/define/write', 'LwM2M Definition Write', 'Create and Update LwM2M Definition Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/define/write') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'hierarchy/item/write', 'Layer Item Write', 'Create and Update Layer Item Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='hierarchy/item/write') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'hierarchy/title', 'Layer Title', 'All of Layer Title Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='hierarchy/title') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/security-configure', 'Lwm2m Device Security Configure', 'All of Lwm2m Device Security Configure',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/security-configure') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'user/account/write', 'User Account Write', 'Create and Update User Account Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='user/account/write') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'user/level/write', 'User Level Write', 'Create and Update User Level Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='user/level/write') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'user/permission/write', 'User Permission Write', 'Create and Update User Permission Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='user/permission/write') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/device/write', 'LwM2M Device Write', 'Create and Update LwM2M Device Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/device/write') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/security-configure/delete', 'LwM2M Device Security Delete', 'Delete LwM2M Device Security Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/security-configure/delete') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/security-configure/read', 'LwM2M Device Security Read', 'Read LwM2M Device Security Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/security-configure/read') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/security-configure/write', 'LwM2M Device Security Write', 'Create and Update LwM2M Device Security Condition',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/security-configure/write') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO user_permission(seq,id,name_en,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'lwm2m/access/firmware', 'firmware', 'firmware',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='lwm2m/access/firmware') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');


INSERT INTO public.user_level(seq,user_auth_level_id, name, name_en, rights, note, inserted, updated, useclass)
SELECT nextval('user_level_seq'), 1, '', 'User', '', '',Now(), null, 1
WHERE NOT EXISTS (SELECT * FROM public.user_level WHERE user_auth_level_id=1)
AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.user_level(seq,user_auth_level_id, name, name_en, rights, note, inserted, updated, useclass)
SELECT nextval('user_level_seq'), 100, 'Tenant', 'Tenant admin', 'hierarchy,lwm2m/device/delete,lwm2m/device/read,lwm2m/device/write,lwm2m/security/read,user/account/read,user/level/read', '',Now(), null, 1
WHERE NOT EXISTS (SELECT * FROM public.user_level WHERE user_auth_level_id=100)
AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.user_level(seq,user_auth_level_id, name, name_en, rights, note, inserted, updated, useclass)
SELECT nextval('user_level_seq'), 970, '','System admin', 'hierarchy,lwm2m/device/read,lwm2m/security/read,user/account/read,user/level/read', '',Now(), null, 1
WHERE NOT EXISTS (SELECT * FROM public.user_level WHERE user_auth_level_id=970)
AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');


INSERT INTO public.hierarchy_group(seq, id, name, inserted, updated, slug)
SELECT nextval('hierarchy_group_seq'), 'domains', 'Layers', Now(), Now(), 'layer'
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_group WHERE id='domains');

INSERT INTO public.hierarchy_item(seq, depth, name, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 0, 'Unallocated', 0, 0, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq = (SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 0);

INSERT INTO public.hierarchy_item(seq, depth, name, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 0, 'Default', 0, 1, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE (SELECT count(*) FROM public.hierarchy_item WHERE hierarchy_group_seq = (SELECT seq FROM public.hierarchy_group WHERE id='domains')) <= 2;


update public.hierarchy_group set unclassified_seq = (select seq from public.hierarchy_item where hierarchy_group_seq = (SELECT seq FROM public.hierarchy_group WHERE id='domains') and name ='Unallocated') where id = 'domains' and unclassified_seq is null;

INSERT INTO public.hierarchy_item(seq, depth, name, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 0, 'Total', 0, -1, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = -1);

-----------------------------
-- TEST Setting
-----------------------------
INSERT INTO public.setting(seq, classification, key, attribute1, note, inserted, updated, useclass)
SELECT nextval('setting_Seq'), 'TEST1', 'TEST1_KEY', 'true', 'Test1',Now(), null, 1
WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');

INSERT INTO public.setting(seq, classification, key, attribute1, note, inserted, updated, useclass)
SELECT nextval('setting_Seq'), 'TEST2', 'TEST2_KEY', 'true', 'Test2',Now(), null, 1
WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
-----------------------------
-- TEST GROUP
-----------------------------
INSERT INTO public.hierarchy_group(seq, id, name, inserted, updated, slug)
SELECT nextval('hierarchy_group_seq'), 'dummy', 'dummy', Now(), Now(), 'dummy'
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_group WHERE id='dummy');

INSERT INTO public.hierarchy_item(seq, depth, name, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 0, 'Unallocated', 0, 0, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='dummy')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='dummy') and root_order = 0);

update public.hierarchy_group set unclassified_seq = (select seq from public.hierarchy_item where hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='dummy') and name ='Unallocated') where id = 'dummy' and unclassified_seq is null;
-----------------------------
-- TEST ITEM ( start seq : 5)
-----------------------------
INSERT INTO public.hierarchy_item(seq, depth, name, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 0, 'Root1', 0, 2, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 2 and child_order = 0);

INSERT INTO public.hierarchy_item(seq, depth, name, id, parent_seq, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 1, 'Root1-1', 'Root1-1', 5, 1, 2, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 2 and child_order = 1);

INSERT INTO public.hierarchy_item(seq, depth, name, parent_seq, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 1, 'Root1-2', 5, 2, 2, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 2 and child_order = 2);

INSERT INTO public.hierarchy_item(seq, depth, name, parent_seq, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 2, 'Root1-2-1', 7, 3, 2, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 2 and child_order = 3);

INSERT INTO public.hierarchy_item(seq, depth, name, parent_seq, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 3, 'Root1-2-1-1', 8, 4, 2, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 2 and child_order = 4);

INSERT INTO public.hierarchy_item(seq, depth, name, parent_seq, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 2, 'Root1-2-2', 7, 5, 2, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 2 and child_order = 5);

INSERT INTO public.hierarchy_item(seq, depth, name, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 1, 'Root1-3', 6, 2, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 2 and child_order = 6);

INSERT INTO public.hierarchy_item(seq, depth, name, parent_seq, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 2, 'Root1-3-1', 11, 7, 2, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 2 and child_order = 7);

INSERT INTO public.hierarchy_item(seq, depth, name, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 1, 'Root1-4', 8, 2, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 2 and child_order = 8);

INSERT INTO public.hierarchy_item(seq, depth, name, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 0, 'Root2', 0, 3, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 3 and child_order = 0);

-- TEST Move ITEM seq start : 15 ----------

INSERT INTO public.hierarchy_item(seq, depth, name, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 0, 'Root3', 0, 4, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 4 and child_order = 0);

INSERT INTO public.hierarchy_item(seq, depth, name, id, parent_seq, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 1, 'Root3-1', 'Root3-1', 15, 1, 4, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 4 and child_order = 1);

INSERT INTO public.hierarchy_item(seq, depth, name, parent_seq, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 1, 'Root3-2', 15, 2, 4, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 4 and child_order = 2);

INSERT INTO public.hierarchy_item(seq, depth, name, parent_seq, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 2, 'Root3-2-1', 17, 3, 4, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 4 and child_order = 3);

INSERT INTO public.hierarchy_item(seq, depth, name, parent_seq, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 3, 'Root3-2-1-1', 18, 4, 4, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 4 and child_order = 4);

INSERT INTO public.hierarchy_item(seq, depth, name, parent_seq, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 2, 'Root3-2-2', 17, 5, 4, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 4 and child_order = 5);

INSERT INTO public.hierarchy_item(seq, depth, name, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 1, 'Root3-3', 6, 4, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 4 and child_order = 6);

INSERT INTO public.hierarchy_item(seq, depth, name, parent_seq, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 2, 'Root3-3-1', 21, 7, 4, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 4 and child_order = 7);

INSERT INTO public.hierarchy_item(seq, depth, name, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 1, 'Root1-4', 8, 4, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 4 and child_order = 8);

INSERT INTO public.hierarchy_item(seq, depth, name, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 0, 'Root4', 0, 5, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='domains')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='domains') and root_order = 5 and child_order = 0);


------------------------------
--------------------------------------------------------
-- Hierarchy Group: Lwm2m Device Type
--------------------------------------------------------

INSERT INTO public.hierarchy_group(seq, id, name, inserted, updated, slug)
SELECT nextval('hierarchy_group_seq'), 'lwm2m-device-types', 'lwm2m-device-types', Now(), Now(), 'type'
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_group WHERE id='lwm2m-device-types');

INSERT INTO public.hierarchy_item(seq, depth, name, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 0, 'Unallocated', 0, 0, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='lwm2m-device-types')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='lwm2m-device-types') and root_order = 0);

update public.hierarchy_group set unclassified_seq = (select seq from public.hierarchy_item where hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='lwm2m-device-types') and name ='Unallocated') where id = 'lwm2m-device-types' and unclassified_seq is null;

INSERT INTO public.hierarchy_item(seq, depth, name, child_order, root_order, inserted, updated, hierarchy_group_seq)
SELECT nextval('hierarchy_item_seq'), 0, 'Total', 0, -1, Now(), Now(), (SELECT seq FROM public.hierarchy_group WHERE id='lwm2m-device-types')
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_item WHERE hierarchy_group_seq=(SELECT seq FROM public.hierarchy_group WHERE id='lwm2m-device-types') and root_order = -1);

----------------
-- TEST DEVICE
----------------
INSERT INTO public.lwm2m_device(seq, active, bindingmode, connection,  hostaddress, id, lifetimeinsec, port, regtype, registrationid, useclass, hierarchy_item_seq, type_seq)
SELECT nextval('device_seq'), false, 0, 'udp', '127.0.0.1', 'reg_test', 300, 3131, 'REGISTRATION', 'reg_test', 1, 1, 4
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_device WHERE id= 'reg_test' and registrationid = 'reg_test');

INSERT INTO public.lwm2m_device(seq, active, bindingmode, connection,  hostaddress, id, lifetimeinsec, port, regtype, registrationid, useclass, hierarchy_item_seq, type_seq)
SELECT nextval('device_seq'), false, 0, 'udp', '127.0.0.1', 'by_device_id', 300, 3132, 'REGISTRATION', 'by_device_id', 1, 1, 25
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_device WHERE id= 'by_device_id' and registrationid = 'by_device_id');

INSERT INTO public.lwm2m_device(seq, active, bindingmode, connection,  hostaddress, id, lifetimeinsec, port, regtype, registrationid, useclass, hierarchy_item_seq, type_seq)
SELECT nextval('device_seq'), false, 0, 'udp', '127.0.0.1', 'update1', 300, 3133, 'REGISTRATION', 'update1', 1, 1, 4
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_device WHERE id= 'update1' and registrationid = 'update1');

INSERT INTO public.lwm2m_device(seq, active, bindingmode, connection,  hostaddress, id, lifetimeinsec, port, regtype, registrationid, useclass, hierarchy_item_seq, type_seq)
SELECT nextval('device_seq'), false, 0, 'udp', '127.0.0.1', 'update2', 300, 3134, 'REGISTRATION', 'update2', 1, 1, 4
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_device WHERE id= 'update2' and registrationid = 'update2');

INSERT INTO public.lwm2m_device(seq, active, bindingmode, connection,  hostaddress, id, lifetimeinsec, port, regtype, registrationid, useclass, hierarchy_item_seq, type_seq)
SELECT nextval('device_seq'), false, 0, 'udp', '127.0.0.1', 'delete1', 300, 3134, 'REGISTRATION', 'delete1', 1, 1, 4
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_device WHERE id= 'delete1' and registrationid = 'delete1');

INSERT INTO public.lwm2m_device(seq, active, bindingmode, connection,  hostaddress, id, lifetimeinsec, port, regtype, registrationid, useclass, hierarchy_item_seq, type_seq)
SELECT nextval('device_seq'), false, 0, 'udp', '127.0.0.1', 'delete2', 300, 3134, 'REGISTRATION', 'delete2', 1, 1, 4
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_device WHERE id= 'delete2' and registrationid = 'delete2');

INSERT INTO public.lwm2m_device(seq, active, bindingmode, connection,  hostaddress, id, lifetimeinsec, port, regtype, registrationid, useclass, hierarchy_item_seq, type_seq)
SELECT nextval('device_seq'), false, 0, 'udp', '127.0.0.1', 'delete3', 300, 3134, 'REGISTRATION', 'delete3', 1, 1, 4
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_device WHERE id= 'delete3' and registrationid = 'delete3');

INSERT INTO public.lwm2m_device(seq, active, bindingmode, connection,  hostaddress, id, lifetimeinsec, port, regtype, registrationid, useclass, hierarchy_item_seq, type_seq)
SELECT nextval('device_seq'), false, 0, 'udp', '127.0.0.1', 'delete4', 300, 3134, 'REGISTRATION', 'delete4', 1, 1, 4
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_device WHERE id= 'delete4' and registrationid = 'delete4');

INSERT INTO public.lwm2m_device(seq, active, bindingmode, connection,  hostaddress, id, lifetimeinsec, port, regtype, registrationid, useclass, hierarchy_item_seq, type_seq)
SELECT nextval('device_seq'), false, 0, 'udp', '127.0.0.1', 'delete5', 300, 3134, 'REGISTRATION', 'delete5', 1, 1, 4
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_device WHERE id= 'delete5' and registrationid = 'delete5');

INSERT INTO public.lwm2m_device(seq, active, bindingmode, connection,  hostaddress, id, lifetimeinsec, port, regtype, registrationid, useclass, hierarchy_item_seq, type_seq, lastupdate)
SELECT nextval('device_seq'), true, 0, 'udp', '127.0.0.1', 'deactive_test', 300, 3134, 'REGISTRATION', 'deactive_test', 1, 1, 4, '2020-01-01'
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_device WHERE id= 'deactive_test' and registrationid = 'deactive_test');

INSERT INTO public.lwm2m_device(seq, active, bindingmode, connection,  hostaddress, id, lifetimeinsec, port, regtype, registrationid, useclass, hierarchy_item_seq, type_seq, lastupdate)
SELECT nextval('device_seq'), true, 0, 'udp', '127.0.0.1', 'active_test', 300, 3134, 'REGISTRATION', 'active_test', 1, 1, 4, Now()
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_device WHERE id= 'active_test' and registrationid = 'active_test');

----------------
-- TEST DEVICE ExtendValue
----------------
INSERT INTO public.lwm2m_device_extend_value(seq, device_seq)
SELECT nextval('device_extend_value_seq'), 1
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_device_extend_value WHERE device_seq = 1);
--------------------
-- Test Object Definition
--------------------
INSERT INTO public.lwm2m_object(seq, id, name, mandatory, instancetype, version, description) SELECT nextval('lwm2m_object_seq'),40000,'Test Definition',TRUE,'single','1.0','Test Definition' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
--------------------
-- Test Object Permission
--------------------
INSERT INTO public.lwm2m_object_permission(id, useClass) 
VALUES(9999, 1);

INSERT INTO public.lwm2m_object_permission(id, useClass) 
SELECT 10000, 1
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_object_permission WHERE id= 10000);

INSERT INTO public.lwm2m_object_permission(id, useClass) 
SELECT 20000, 1
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_object_permission WHERE id= 20000);

---------
-- Test Resource Permission
---------
INSERT INTO public.lwm2m_resource_permission(id, object_auth_id, useclass)
SELECT 5700, 9999, 1
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_resource_permission WHERE id= 5700 and object_auth_id = 9999 );

INSERT INTO public.lwm2m_resource_permission(id, object_auth_id, useclass)
SELECT 5701, 9999, 1
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_resource_permission WHERE id= 5701 and object_auth_id = 9999 );

INSERT INTO public.lwm2m_resource_permission(id, object_auth_id, useclass)
SELECT 5702, 9999, 1
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_resource_permission WHERE id= 5702 and object_auth_id = 9999 );

INSERT INTO public.lwm2m_resource_permission(id, object_auth_id, useclass)
SELECT 5703, 9999, 1
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_resource_permission WHERE id= 5703 and object_auth_id = 9999 );

---------
-- Test Security
---------
INSERT INTO public.lwm2m_security(securityid, endpoint, useclass, usex509cert)
SELECT nextval('HibSecurity_Seq'), 'x509_test', 1, true
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_security WHERE endpoint = 'x509_test');

INSERT INTO public.lwm2m_security(securityid, endpoint, useclass, usex509cert)
SELECT nextval('HibSecurity_Seq'), 'delete_test', 1, true
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_security WHERE endpoint = 'delete_test');

INSERT INTO public.lwm2m_security(securityid, endpoint, useclass, usex509cert)
SELECT nextval('HibSecurity_Seq'), 'delete_test2', 1, true
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_security WHERE endpoint = 'delete_test2');

INSERT INTO public.lwm2m_security(securityid, endpoint, useclass, usex509cert)
SELECT nextval('HibSecurity_Seq'), 'delete_test3', 1, true
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_security WHERE endpoint = 'delete_test3');

---------
-- Test User Level
---------
INSERT INTO public.user_level(seq,user_auth_level_id, name, name_en, rights, note, inserted, updated, useclass)
SELECT nextval('user_level_seq'), 10000, '', 'Test Level', 'hierarchy,lwm2m/device/read,lwm2m/security/read,user/account/read,user/level/read', '',Now(), null, 1
WHERE NOT EXISTS (SELECT * FROM public.user_level WHERE user_auth_level_id=10000)
AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
---------
-- Test User
---------
INSERT INTO public.user_account(seq, id, name, name_en, password, email, alias, note, inserted, updated, useclass, hierarchy_item_seq)
SELECT 1000, 'delete-user1', 'delete-user1', 'delete-user1', '$2a$10$RWzhz.o7p3O9UbSrS/eZz.g1Ok0WlMXVn7B13uLlJQJvuPOYWuB8S', 'delete-user1@iot-based.system', '', '', Now(), null, 1, (select unclassified_seq from public.hierarchy_group where id='domains')
WHERE NOT EXISTS (SELECT * FROM public.user_account WHERE id='delete-user1')
AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');

INSERT INTO public.user_account(seq, id, name, name_en, password, email, alias, note, inserted, updated, useclass, hierarchy_item_seq)
SELECT 1001, 'delete-user2', 'delete-user2', 'delete-user2', '$2a$10$RWzhz.o7p3O9UbSrS/eZz.g1Ok0WlMXVn7B13uLlJQJvuPOYWuB8S', 'delete-user2@iot-based.system', '', '', Now(), null, 1, (select unclassified_seq from public.hierarchy_group where id='domains')
WHERE NOT EXISTS (SELECT * FROM public.user_account WHERE id='delete-user2')
AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');

INSERT INTO public.user_account(seq, id, name, name_en, password, email, alias, note, inserted, updated, useclass, hierarchy_item_seq)
SELECT 1002, 'delete-user3', 'delete-user3', 'delete-user3', '$2a$10$RWzhz.o7p3O9UbSrS/eZz.g1Ok0WlMXVn7B13uLlJQJvuPOYWuB8S', 'delete-user3@iot-based.system', '', '', Now(), null, 1, (select unclassified_seq from public.hierarchy_group where id='domains')
WHERE NOT EXISTS (SELECT * FROM public.user_account WHERE id='delete-user3')
AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
--------
-- Test ObservationInfo
--------
INSERT INTO public.lwm2m_observation_info(seq, endpoint, path, observe, watch)
SELECT nextval('ObservationInfo_Seq'), 'test', '/3303/0/5700', true, false
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_observation_info WHERE endpoint = 'test' and path = '/3303/0/5700');

INSERT INTO public.lwm2m_observation_info(seq, endpoint, path, observe, watch)
SELECT nextval('ObservationInfo_Seq'), 'test', '/3303/0/5701', true, false
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_observation_info WHERE endpoint = 'test' and path = '/3303/0/5701');

INSERT INTO public.lwm2m_observation_info(seq, endpoint, path, observe, watch)
SELECT nextval('ObservationInfo_Seq'), 'delete', '/3303/0/5700', true, false
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_observation_info WHERE endpoint = 'delete' and path = '/3303/0/5700');

INSERT INTO public.lwm2m_observation_info(seq, endpoint, path, observe, watch)
SELECT nextval('ObservationInfo_Seq'), 'delete', '/3303/0/5701', true, false
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_observation_info WHERE endpoint = 'delete' and path = '/3303/0/5701');

INSERT INTO public.lwm2m_observation_info(seq, endpoint, path, observe, watch)
SELECT nextval('ObservationInfo_Seq'), 'delete', '/3303/0/5702', true, false
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_observation_info WHERE endpoint = 'delete' and path = '/3303/0/5702');

INSERT INTO public.lwm2m_observation_info(seq, endpoint, path, observe, watch)
SELECT nextval('ObservationInfo_Seq'), 'delete2', '/3303/0/5702', true, false
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_observation_info WHERE endpoint = 'delete2' and path = '/3303/0/5702');

INSERT INTO public.lwm2m_observation_info(seq, endpoint, path, observe, watch)
SELECT nextval('ObservationInfo_Seq'), 'delete3', '/3303/0/5702', true, false
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_observation_info WHERE endpoint = 'delete3' and path = '/3303/0/5702');

INSERT INTO public.lwm2m_observation_info(seq, endpoint, path, observe, watch)
SELECT nextval('ObservationInfo_Seq'), 'delete4', '/3303/0/5702', true, false
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_observation_info WHERE endpoint = 'delete4' and path = '/3303/0/5702');

INSERT INTO public.lwm2m_observation_info(seq, endpoint, path, observe, watch)
SELECT nextval('ObservationInfo_Seq'), 'update_test', '/3303/0/5702', true, false
WHERE NOT EXISTS (SELECT * FROM public.lwm2m_observation_info WHERE endpoint = 'update_test' and path = '/3303/0/5702');
--------
-- Test User Permission
--------
INSERT INTO user_permission(seq,id,name,script_en,useclass,usevalue,inserted) select nextval('user_auth_right_seq'), 'test/access', 'test', 'test',1,FALSE,now() WHERE NOT EXISTS (SELECT * FROM public.user_permission WHERE id='test/access') AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
--------
-- Test TemporaryFile
--------
INSERT INTO public.file_temporary(key, ext, id, name)
SELECT 'firmware1', 'bin', 'firmware1', 'firmware1.bin'
WHERE NOT EXISTS (SELECT * FROM public.file_temporary WHERE key = 'firmware1');

INSERT INTO public.file_temporary(key, ext, id, name)
SELECT 'firmware2', 'bin', 'firmware2', 'firmware2.bin'
WHERE NOT EXISTS (SELECT * FROM public.file_temporary WHERE key = 'firmware2');

INSERT INTO public.file_temporary(key, ext, id, name)
SELECT 'firmware3', 'bin', 'firmware3', 'firmware3.bin'
WHERE NOT EXISTS (SELECT * FROM public.file_temporary WHERE key = 'firmware3');

INSERT INTO public.file_temporary(key, ext, id, name)
SELECT 'firmware4', 'bin', 'firmware4', 'firmware4.bin'
WHERE NOT EXISTS (SELECT * FROM public.file_temporary WHERE key = 'firmware4');

--------
-- Test File
--------
INSERT INTO public.file(key, file_ext, id, file_name)
SELECT 'firmware1', 'bin', 'firmware1', 'firmware1.bin'
WHERE NOT EXISTS (SELECT * FROM public.file WHERE key = 'firmware1');

INSERT INTO public.file(key, file_ext, id, file_name)
SELECT 'firmware2', 'bin', 'firmware2', 'firmware2.bin'
WHERE NOT EXISTS (SELECT * FROM public.file WHERE key = 'firmware2');

INSERT INTO public.file(key, file_ext, id, file_name)
SELECT 'firmware3', 'bin', 'firmware3', 'firmware3.bin'
WHERE NOT EXISTS (SELECT * FROM public.file WHERE key = 'firmware3');

INSERT INTO public.file(key, file_ext, id, file_name)
SELECT 'firmware4', 'bin', 'firmware4', 'firmware4.bin'
WHERE NOT EXISTS (SELECT * FROM public.file WHERE key = 'firmware4');

INSERT INTO public.file(key, file_ext, id, file_name)
SELECT 'firmware5', 'bin', 'firmware5', 'firmware5.bin'
WHERE NOT EXISTS (SELECT * FROM public.file WHERE key = 'firmware5');
--------
-- Test Firmware
--------
INSERT INTO public.firmware(seq, version, file_key)
SELECT nextval('Firmwares_seq'), '1', 'firmware1'
WHERE NOT EXISTS (SELECT * FROM public.firmware WHERE file_key = 'firmware1');

INSERT INTO public.firmware(seq, version, file_key)
SELECT nextval('Firmwares_seq'), '2', 'firmware2'
WHERE NOT EXISTS (SELECT * FROM public.firmware WHERE file_key = 'firmware2');

INSERT INTO public.firmware(seq, version, file_key)
SELECT nextval('Firmwares_seq'), '3', 'firmware3'
WHERE NOT EXISTS (SELECT * FROM public.firmware WHERE file_key = 'firmware3');

INSERT INTO public.firmware(seq, version, file_key)
SELECT nextval('Firmwares_seq'), '4', 'firmware4'
WHERE NOT EXISTS (SELECT * FROM public.firmware WHERE file_key = 'firmware4');

INSERT INTO public.firmware(seq, version, file_key)
SELECT nextval('Firmwares_seq'), '5', 'firmware5'
WHERE NOT EXISTS (SELECT * FROM public.firmware WHERE file_key = 'firmware5');

--------------------------------------------------------
--2010 Hierarchy Domain Titles
--------------------------------------------------------

INSERT INTO public.hierarchy_title(seq, depth, name, hierarchy_group_seq, icon, inserted, updated)
SELECT nextval('hierarchy_title_seq'), 0, 'Tenant', (SELECT seq FROM public.hierarchy_group WHERE id='domains'), 'building', Now(), Now()
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_title WHERE hierarchy_group_seq = (SELECT seq FROM public.hierarchy_group WHERE id='domains') and depth = 0)
AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');

INSERT INTO public.hierarchy_title(seq, depth, name, hierarchy_group_seq, icon, inserted, updated)
SELECT nextval('hierarchy_title_seq'), 1, 'Customer', (SELECT seq FROM public.hierarchy_group WHERE id='domains'), 'user', Now(), Now()
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_title WHERE hierarchy_group_seq = (SELECT seq FROM public.hierarchy_group WHERE id='domains') and depth = 1)
AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');

INSERT INTO public.hierarchy_title(seq, depth, name, hierarchy_group_seq, icon, inserted, updated)
SELECT nextval('hierarchy_title_seq'), 2, 'Property', (SELECT seq FROM public.hierarchy_group WHERE id='domains'), 'store', Now(), Now()
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_title WHERE hierarchy_group_seq = (SELECT seq FROM public.hierarchy_group WHERE id='domains') and depth = 2)
AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');

INSERT INTO public.hierarchy_title(seq, depth, name, hierarchy_group_seq, icon, inserted, updated)
SELECT nextval('hierarchy_title_seq'), 3, 'Zone', (SELECT seq FROM public.hierarchy_group WHERE id='domains'), 'floor', Now(), Now()
WHERE NOT EXISTS (SELECT * FROM public.hierarchy_title WHERE hierarchy_group_seq = (SELECT seq FROM public.hierarchy_group WHERE id='domains') and depth = 3)
AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');


INSERT INTO public.user_level(seq,user_auth_level_id, name, name_en, rights, note, inserted, updated, useclass)
SELECT nextval('user_level_seq'), 980, '', 'Super admin', '', '',Now(), null, 1
WHERE NOT EXISTS (SELECT * FROM public.user_level WHERE user_auth_level_id=980)
AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.user_level(seq,user_auth_level_id, name, name_en, rights, note, inserted, updated, useclass)
SELECT nextval('user_level_seq'), 990, '', 'Hyper admin', '', '',Now(), null, 1
WHERE NOT EXISTS (SELECT * FROM public.user_level WHERE user_auth_level_id=990)
AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.user_account(seq, id, name, name_en, password, email, alias, user_level_seq, note, inserted, updated, useclass, hierarchy_item_seq)
SELECT nextval('user_seq'), 'hyper-admin', 'Hyper Administrator', 'Hyper Administrator', '$2a$10$tW/FXUaQO621vs8uOBH5DuBBeXKOM.vV214oHNZJcfgW6oqFO3XGa', 'hyper-admin@iot-based.system', '', (select seq from user_level where user_auth_level_id = 990) , '', Now(), null, 1, (select unclassified_seq from public.hierarchy_group where id='domains')
WHERE NOT EXISTS (SELECT * FROM public.user_account WHERE id='hyper-admin')
AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.user_account(seq, id, name, name_en, password, email, alias, user_level_seq, note, inserted, updated, useclass, hierarchy_item_seq)
SELECT nextval('user_seq'), 'super-admin', 'Super Administrator', 'Super Administrator', '$2a$10$c6Y/fs3t75bZF.pqhk3xoOzgqR3ShilKBocznrJ22h7kpQfkXY9sS', 'super-admin@iot-based.system', '', (select seq from user_level where user_auth_level_id = 980), '', Now(), null, 1, (select unclassified_seq from public.hierarchy_group where id='domains')
WHERE NOT EXISTS (SELECT * FROM public.user_account WHERE id='super-admin')
AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.user_account(seq, id, name, name_en, password, email, alias, user_level_seq, note, inserted, updated, useclass, hierarchy_item_seq)
SELECT nextval('user_seq'), 'admin', 'Administrator', 'Administrator', '$2a$10$RWzhz.o7p3O9UbSrS/eZz.g1Ok0WlMXVn7B13uLlJQJvuPOYWuB8S', 'admin@iot-based.system', '', (select seq from user_level where user_auth_level_id = 970), '', Now(), null, 1, (select unclassified_seq from public.hierarchy_group where id='domains')
WHERE NOT EXISTS (SELECT * FROM public.user_account WHERE id='admin')
AND NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');


INSERT INTO public.lwm2m_object(seq, id, name, mandatory, instancetype, version, description) SELECT nextval('lwm2m_object_seq'),20801,'IPSO NH3',FALSE,'multiple','1.0','ultraviolet' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_object(seq, id, name, mandatory, instancetype, version, description) SELECT nextval('lwm2m_object_seq'),20802,'IPSO CO2',FALSE,'multiple','1.0','AmbientLight' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_object(seq, id, name, mandatory, instancetype, version, description) SELECT nextval('lwm2m_object_seq'),20901,'IPSO Slope',FALSE,'multiple','1.0',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_object(seq, id, name, mandatory, instancetype, version, description) SELECT nextval('lwm2m_object_seq'), 20902,'IPSO Vibration',FALSE,'multiple','1.0',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_object(seq, id, name, mandatory, instancetype, version, description) SELECT nextval('lwm2m_object_seq'), 20903,'IPSO Wind Speed',FALSE,'multiple','1.0',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_object(seq, id, name, mandatory, instancetype, version, description) SELECT nextval('lwm2m_object_seq'), 20904,'IPSO Ultrasonic',FALSE,'multiple','1.0',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_object(seq, id, name, mandatory, instancetype, version, description) SELECT nextval('lwm2m_object_seq'), 21980,'Sensor Node Security',FALSE,'multiple','1.0','Gateway and Security Security Configures' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');;
INSERT INTO public.lwm2m_object(seq, id, name, mandatory, instancetype, version, description) SELECT nextval('lwm2m_object_seq'), 22222,'UpdateTest',FALSE,'multiple','1.0',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_object(seq, id, name, mandatory, instancetype, version, description) SELECT nextval('lwm2m_object_seq'), 31000,'Sensor Information',FALSE,'single','1.0',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_object(seq, id, name, mandatory, instancetype, version, description) SELECT nextval('lwm2m_object_seq'), 31001,'Sensor Status',FALSE,'single','1.0',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_object(seq, id, name, mandatory, instancetype, version, description) SELECT nextval('lwm2m_object_seq'), 31002,'Sensor Control',FALSE,'single','1.0',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_object(seq, id, name, mandatory, instancetype, version, description) SELECT nextval('lwm2m_object_seq'), 31003,'Tilt Angle',FALSE,'single','1.0',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_object(seq, id, name, mandatory, instancetype, version, description) SELECT nextval('lwm2m_object_seq'), 31004,'AdjustedTiltAngle',TRUE,'single','1.0',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_object(seq, id, name, mandatory, instancetype, version, description) SELECT nextval('lwm2m_object_seq'), 31005,'HumanDetect(ToF Client)',TRUE,'single','1.0',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');

INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 20801),5700,'Sensor Value',TRUE,'single',null,'R',null,'FLOAT','ppm',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 20801),5701,'Sensor Units',FALSE,'single',null,'R',null,'STRING','ppm',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 20802),5700,'Sensor Value',TRUE,'single',null,'R',null,'FLOAT','ppm','Last or Current Measured Value from the Sensor' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 20802),5701,'Sensor Units',FALSE,'single',null,'R',null,'STRING','ppm',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 20901),5700,'Sensor Value',TRUE,'single',null,'R',null,'FLOAT','deg','Last or Current Measured Value from the Sensor' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 20901),5701,'Sensor Units',FALSE,'single',null,'R',null,'STRING','deg',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 20902),5700,'Sensor Value',TRUE,'single',null,'R',null,'FLOAT','mm','Last or Current Measured Value from the Sensor' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 20902),5701,'Sensor Units',FALSE,'single',null,'R',null,'STRING',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 20903),5700,'Sensor Value',TRUE,'single',null,'R',null,'FLOAT','m/s','Last or Current Measured Value from the Sensor' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 20903),5701,'Sensor Units',FALSE,'single',null,'R',null,'STRING','m/s',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 20904),5700,'Sensor Value',TRUE,'single',null,'R',null,'FLOAT','mm','Last or Current Measured Value from the Sensor' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 20904),5701,'Sensor Units',FALSE,'single',null,'R',null,'STRING','mm',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
--open lab 
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 21980),5700,'Sensor to Gateway Test Value',FALSE,'single',null,'R',null,'STRING',null,'Display Security Method for Sensor Node to Gateway Value' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 21980),5701,'Gateway to Sensor Test Value',FALSE,'single',null,'R',null,'STRING',null,'Display Security Method for Gateway to Sensor Node Value' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 21980),5801,'Sensor to Gateway Method',TRUE,'single',null,'RW',null,'STRING',null,'Security Method for Sensor Node to Gateway' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 21980),5802,'Gateway to Sensor Test Value',TRUE,'single',null,'RW',null,'STRING',null,'Security Method for Gateway to Sensor Node' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
--open lab
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31000),11,'Kernel_Version',FALSE,'Single',null,'R',null,'STRING',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31000),20,'MacAddress',FALSE,'single',null,'R',null,'STRING',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31000),41,'Fpga_Version',FALSE,'Single',null,'R',null,'STRING',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31000),42,'Eeprom_Version',FALSE,'Single',null,'R',null,'STRING',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31000),43,'Build_Date',FALSE,'Single',null,'R',null,'STRING',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31000),45,'Customer_Code',FALSE,'Single',null,'R',null,'STRING',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31001),2,'Status_LddTemp',TRUE,'single',null,'R',null,'INTEGER',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31001),3,'Status_LdOutput',TRUE,'single',null,'R',null,'INTEGER',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31001),4,'Status_OverCurrent',TRUE,'single',null,'R',null,'INTEGER',null,'LDD temp bit6, 0:normal, 1: abnormal' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31001),11,'StandbyMode',FALSE,'single',null,'RW',null,'INTEGER',null,'LD output bit5, 0:normal, 1: abnormal' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31001),30,'OperationMode',FALSE,'single',null,'RW',null,'INTEGER',null,'over current bit4, 0:normal, 1: abnormal' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31001),31,'OperationTime_Hours',FALSE,'Single',null,'R',null,'INTEGER',null,'standby mode 0:OFF,1:ON' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31001),32,'OperationTime_Minutes',FALSE,'Single',null,'R',null,'INTEGER',null,'Operation mode 0(default):normal,1:bed,2:toilet' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31001),40,'LifeStatus',FALSE,'single',null,'R',null,'INTEGER',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31001),60,'SystemStatus_Cpu',TRUE,'single',null,'R',null,'INTEGER',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31001),61,'SystemStatus_Memory',FALSE,'Single',null,'R',null,'INTEGER',null,'Life status by LD operation time;0: normal,1: warning' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31001),62,'SystemStatus_Disk',FALSE,'Single',null,'R',null,'INTEGER',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31001),70,'health',TRUE,'single',null,'R',null,'INTEGER',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31001),71,'Error_code',TRUE,'single',null,'R',null,'STRING',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),1,'NumOfOutputImage',FALSE,'single',null,'RW',null,'INTEGER',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),2,'S_OutputImage1',FALSE,'single',null,'RW',null,'INTEGER',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),3,'S_OutputImage2',FALSE,'single',null,'RW',null,'INTEGER',null,'Number of output image 1(default),2 ' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),4,'S_BgImageReset',FALSE,'single',null,'W',null,'INTEGER',null,'1:Depth image(default),2:moving body image,3:background image,4:IR image' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),5,'S_BgUpdateInterval',FALSE,'single',null,'RW',null,'INTEGER',null,'1:Depth image(default),2:moving body image,3:background image,4:IR image' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),6,'S_BgUpdateQuantity',FALSE,'single',null,'RW',null,'INTEGER',null,'1: Reset' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),7,'DownScale',FALSE,'single',null,'RW',null,'INTEGER',null,'1:1min,2:3min,3:5min,4:10min,5:30min,6:1hour,7:2hours,8:5hours' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),8,'DistanceMode',FALSE,'single',null,'RW',null,'INTEGER',null,'1:0%,2:10%...11:100%' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),9,'SignalThresh1',FALSE,'single',null,'RW',null,'INTEGER',null,'1:1/2(default),2:1/4,3:1/8,4:1/10,5:1/16,6:1/20' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),10,'SignalThresh2',FALSE,'single',null,'RW',null,'INTEGER',null,'0:3.3m,1:6.6m(default),2:13.2m,3:9.9m' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),11,'Vgain',FALSE,'single',null,'RW',null,'INTEGER',null,'threshold;0~4095' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),12,'PulsePatternNo (old type)',FALSE,'single',null,'RW',null,'INTEGER',null,'threshold;0~4095' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),13,'FrameRateParam',FALSE,'single',null,'RW',null,'INTEGER',null,'Vertical Gain;0~15(default:8)' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),14,'PicByte',FALSE,'single',null,'RW',null,'INTEGER',null,'1(default)~25' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),15,'ImageKind',FALSE,'single',null,'RW',null,'INTEGER',null,'0(default)~32' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),16,'DistanceModePulsePatternNo0 (new type)',FALSE,'single',null,'RW',null,'INTEGER',null,'1:1Byte,2:2Byte' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),17,'DistanceModePulsePatternNo1 (new type)',FALSE,'single',null,'RW',null,'INTEGER',null,'0:Depth image,1:IR image' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),18,'DistanceModePulsePatternNo2 (new type)',FALSE,'single',null,'RW',null,'INTEGER',null,'0(default),1,2,3' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),19,'DistanceModePulsePatternNo3 (new type)',FALSE,'single',null,'RW',null,'INTEGER',null,'0(default),1,2,3' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),20,'ImageDirection',FALSE,'single',null,'RW',null,'INTEGER',null,'0(default),1,2,3' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),21,'S_NrLevel',FALSE,'single',null,'RW',null,'INTEGER',null,'0(default),1,2,3' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),22,'NrMode',FALSE,'single',null,'RW',null,'INTEGER',null,'0:normal,1:reverse' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),23,'S0S1BgMedian',FALSE,'single',null,'RW',null,'INTEGER',null,'0 - 8  (0:off , 3:default)' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),24,'LongExposureMode',FALSE,'single',null,'RW',null,'INTEGER',null,'0:off, 1:average 3x3, 2: select closest data  (0:defualt)' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31002),25,'LedMode',FALSE,'single',null,'RW',null,'INTEGER',null,'0:median filter off, 1:median filter on' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31003),1,'AttitudeType',FALSE,'single',null,'RW',null,'INTEGER',null,'0:off, 1:x2 exposure' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31003),2,'X Value',TRUE,'single',null,'R',null,'Integer','deg x 10','1:off, 2:Green on, 3,:Green blink, 4:Red on, 5:Red blink, 6:Orange on, 7:Orange blink' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31003),3,'Y Value ',TRUE,'single',null,'R',null,'Integer','deg x 10','1:type A, 2:type B, 3:type C, 4:type, 11:type A, 12:type B, 13:type C, 14:type' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31003),4,'Z Value ',TRUE,'single',null,'R',null,'Integer','deg x 10','Tilt angle X x 10 deg' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31004),1,'SensorDeviationDetection',TRUE,'single',null,'RW',null,'INTEGER',null,'Tilt angle Y x 10 deg' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31004),2,'SensorDeviationDetection_AngleThreshold',TRUE,'single',null,'RW',null,'INTEGER',null,'Tilt angle Z x 10 deg' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31004),3,'SensorDeviationDetection_ContinuousTimes',TRUE,'single',null,'RW',null,'INTEGER',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31004),4,'X Value',TRUE,'single',null,'R',null,'INTEGER',null,'1~900' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31004),5,'Y Value',TRUE,'single',null,'R',null,'INTEGER',null,'1~255' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31004),6,'Z Value',TRUE,'single',null,'R',null,'INTEGER',null,'Tilt angle X-axis after sensor fixing' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),1,'IsRunning',TRUE,'Single',null,'R',null,'BOOLEAN',null,'Tilt angle Y-axis after sensor fixing' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),2,'StartTime',TRUE,'Single',null,'R',null,'STRING',null,'Tilt angle Z-axis after sensor fixing' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),3,'AppearTime',TRUE,'single',null,'R',null,'STRING',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),4,'DisappearTime',TRUE,'single',null,'R',null,'STRING',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),5,'CalibrationTime',TRUE,'single',null,'RW',null,'STRING',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),6,'AppVersion',TRUE,'Single',null,'R',null,'STRING',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),7,'State of Track Producer ',TRUE,'single',null,'R',null,'INTEGER',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),8,'State of Count Producer',TRUE,'single',null,'R',null,'INTEGER',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),9,'Interval of reporting Count data',TRUE,'single',null,'RW',null,'INTEGER','second','0: Not created, 1:Created' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),10,'State of Frame Producer to kafka ',TRUE,'single',null,'R',null,'INTEGER',null,'0: Not created, 1:Created' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),11,'Height',TRUE,'single',null,'RW',null,'FLOAT','mm','second' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),12,'Humans',TRUE,'single',null,'R',null,'INTEGER',null,'1bit : IR , 2bit : Depth , 3bit : HumanDetect Enabled' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),13,'StoreId',TRUE,'Single',null,'RW',null,'STRING',null,'mm' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),14,'ToF No.',TRUE,'single',null,'RW','1-999','INTEGER',null,'humans in range of a sensor' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),15,'sX0',TRUE,'single',null,'RW',null,'FLOAT','mm',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),16,'sY0',TRUE,'single',null,'RW',null,'FLOAT','mm',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),17,'Last Received Tof-Kafka CMD',TRUE,'Single',null,'R',null,'STRING',null,'mm' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),18,'brokers',TRUE,'Single',null,'RW',null,'STRING',null,'mm' WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),19,'consumergroup',TRUE,'Single',null,'RW',null,'STRING',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),20,'ClearHuman',TRUE,'Single',null,'E',null,null,null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),21,'ClearCount',TRUE,'Single',null,'E',null,null,null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),22,'FPSHUMANDETECT',TRUE,'single',null,'R',null,'INTEGER',null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),23,'StopHumanDetect',TRUE,'single',null,'E',null,null,null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),24,'StartHumanDetect',TRUE,'single',null,'E',null,null,null,null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),25,'Angle_X',TRUE,'single',null,'RW','0~360','FLOAT','degree',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),26,'Angle_Y',TRUE,'single',null,'RW','0~360','FLOAT','dgree',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),27,'Angle_Z',TRUE,'single',null,'RW','0~360','FLOAT','degree',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.lwm2m_resource(seq, object_seq, id, name, mandatory, instancetype, instancename, operations, range, type, units, description) SELECT nextval('lwm2m_resource_seq'),(select seq from lwm2m_object where id = 31005),28,'Direction',TRUE,'single',null,'RW','0~360','FLOAT','dgree',null WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.setting(seq, classification, key, attribute1, note, inserted, updated, useclass)
SELECT nextval('setting_Seq'), 'DB', 'setting', 'true', 'DB FirstSetting',Now(), null, 1
WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='DB' AND key ='setting' AND attribute1='true');
INSERT INTO public.setting(seq, classification, key, attribute1, note, inserted, updated, useclass)
SELECT nextval('setting_Seq'), 'LWM2M', 'autoreg', 'true', 'Automatic registration of endpoint',Now(), null, 1
WHERE NOT EXISTS (SELECT * FROM public.setting WHERE classification='LWM2M' AND key ='autoreg');