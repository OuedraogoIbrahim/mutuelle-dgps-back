package com.example.gestionmutuelles.Config;

import com.example.gestionmutuelles.Entity.*;
import com.example.gestionmutuelles.Enum.*;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.UTILISATEURS.Repository.*;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.commune.repository.CommuneRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.province.repository.ProvinceRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.region.repository.RegionRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.service.repository.ServiceRepository;
import com.example.gestionmutuelles.Gestion_des_Mutuelles.configuration.service.ConfigurationApplicationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.UUID;

@Configuration
public class FullDataSeeder {

        @Bean
        public CommandLineRunner seedFull(
                        RoleRepository roleRepository,
                        PermissionRepository permissionRepository,
                        RolePermissionRepository rolePermissionRepository,
                        UserRepository userRepository,
                        ParametreSystemeRepository parametreRepository,
                        RegionRepository regionRepository,
                        ProvinceRepository provinceRepository,
                        PasswordEncoder passwordEncoder,
                        CommuneRepository communeRepository,
                        ConfigurationApplicationService configurationService) {
                return args -> {

                        // =====================================================
                        // 1️⃣ INITIALISATION DE LA CONFIGURATION APPLICATION
                        // =====================================================
                        configurationService.initializeDefaultConfigurations();

                        // =====================================================
                        // 2️⃣ ROLES (SANS PREFIX ROLE_)
                        // =====================================================

                        Role superAdmin = roleRepository.findByNom("SUPER_ADMIN")
                                        .orElseGet(() -> roleRepository.save(new Role(
                                                        null,
                                                        "SUPER_ADMIN",
                                                        "Super administrateur avec accès total",
                                                        true)));

                        Role adminDGPS = roleRepository.findByNom("ADMIN_DGPS")
                                        .orElseGet(() -> roleRepository.save(new Role(
                                                        null,
                                                        "ADMIN_DGPS",
                                                        "Administrateur DGPS",
                                                        true)));

                        Role gestionnaireMutuelle = roleRepository.findByNom("GESTIONNAIRE_MUTUELLE")
                                        .orElseGet(() -> roleRepository.save(new Role(
                                                        null,
                                                        "GESTIONNAIRE_MUTUELLE",
                                                        "Gestionnaire de mutuelle",
                                                        true)));

                        Role agentCentre = roleRepository.findByNom("AGENT_CENTRE")
                                        .orElseGet(() -> roleRepository.save(new Role(
                                                        null,
                                                        "AGENT_CENTRE",
                                                        "Agent de centre de santé",
                                                        true)));

                        Role secretariatCotems = roleRepository.findByNom("SECRETARIAT_COTEMS")
                                        .orElseGet(() -> roleRepository.save(new Role(
                                                        null,
                                                        "SECRETARIAT_COTEMS",
                                                        "Secrétariat COTEMS",
                                                        true)));

                        Role utilisateurCotems = roleRepository.findByNom("UTILISATEUR_COTEMS")
                                        .orElseGet(() -> roleRepository.save(new Role(
                                                        null,
                                                        "UTILISATEUR_COTEMS",
                                                        "Utilisateur COTEMS",
                                                        true)));

                        Role validateurAgrement = roleRepository.findByNom("VALIDATEUR_AGREMENT")
                                        .orElseGet(() -> roleRepository.save(new Role(
                                                        null,
                                                        "VALIDATEUR_AGREMENT",
                                                        "Validateur d'agrément",
                                                        true)));

                        Role utilisateurFederation = roleRepository.findByNom("UTILISATEUR_FEDERATION")
                                        .orElseGet(() -> roleRepository.save(new Role(
                                                        null,
                                                        "UTILISATEUR_FEDERATION",
                                                        "Utilisateur Fédération",
                                                        true)));

                        Role utilisateurUnion = roleRepository.findByNom("UTILISATEUR_UNION")
                                        .orElseGet(() -> roleRepository.save(new Role(
                                                        null,
                                                        "UTILISATEUR_UNION",
                                                        "Utilisateur Union",
                                                        true)));

                        Role utilisateurStructureAppui = roleRepository.findByNom("UTILISATEUR_STRUCTURE_APPUI")
                                        .orElseGet(() -> roleRepository.save(new Role(
                                                        null,
                                                        "UTILISATEUR_STRUCTURE_APPUI",
                                                        "Utilisateur Structure d'Appui",
                                                        true)));

                        // =====================================================
                        // 2️⃣ PERMISSIONS
                        // =====================================================

                        if (permissionRepository.count() == 0) {

                                List<Permission> permissions = List.of(

                                                // UTILISATEURS
                                                new Permission("user.create", "Créer utilisateur", "UTILISATEURS",
                                                                ActionPermission.CREATE,
                                                                "user"),
                                                new Permission("user.read", "Lire utilisateur", "UTILISATEURS",
                                                                ActionPermission.READ, "user"),
                                                new Permission("user.update", "Modifier utilisateur", "UTILISATEURS",
                                                                ActionPermission.UPDATE,
                                                                "user"),
                                                new Permission("user.delete", "Supprimer utilisateur", "UTILISATEURS",
                                                                ActionPermission.DELETE,
                                                                "user"),

                                                // MUTUELLES
                                                new Permission("mutuelle.create", "Créer mutuelle", "MUTUELLES",
                                                                ActionPermission.CREATE,
                                                                "mutuelle"),
                                                new Permission("mutuelle.read", "Lire mutuelle", "MUTUELLES",
                                                                ActionPermission.READ,
                                                                "mutuelle"),
                                                new Permission("mutuelle.update", "Modifier mutuelle", "MUTUELLES",
                                                                ActionPermission.UPDATE,
                                                                "mutuelle"),
                                                new Permission("mutuelle.delete", "Supprimer mutuelle", "MUTUELLES",
                                                                ActionPermission.DELETE,
                                                                "mutuelle"),

                                                // CENTRES
                                                new Permission("centre.create", "Créer centre", "CENTRES",
                                                                ActionPermission.CREATE,
                                                                "centre_sante"),
                                                new Permission("centre.read", "Lire centre", "CENTRES",
                                                                ActionPermission.READ, "centre_sante"),
                                                new Permission("centre.update", "Modifier centre", "CENTRES",
                                                                ActionPermission.UPDATE,
                                                                "centre_sante"),
                                                new Permission("centre.delete", "Supprimer centre", "CENTRES",
                                                                ActionPermission.DELETE,
                                                                "centre_sante"));
                        }

                        // =====================================================
                        // 3️⃣ ROLE ↔ PERMISSIONS
                        // =====================================================

                        List<Permission> allPerms = permissionRepository.findAll();

                        // SUPER_ADMIN = TOUTES LES PERMISSIONS
                        for (Permission p : allPerms) {
                                if (!rolePermissionRepository.existsByRoleIdAndPermissionId(superAdmin.getId(),
                                                p.getId())) {
                                        rolePermissionRepository.save(new RolePermission(superAdmin, p));
                                }
                        }

                        // ADMIN_DGPS = TOUTES LES PERMISSIONS
                        for (Permission p : allPerms) {
                                if (!rolePermissionRepository.existsByRoleIdAndPermissionId(adminDGPS.getId(),
                                                p.getId())) {
                                        rolePermissionRepository.save(new RolePermission(adminDGPS, p));
                                }
                        }

                        // GESTIONNAIRE_MUTUELLE = permissions MUTUELLES
                        for (Permission p : allPerms) {
                                if (p.getModule().equals("MUTUELLES")) {
                                        if (!rolePermissionRepository.existsByRoleIdAndPermissionId(
                                                        gestionnaireMutuelle.getId(),
                                                        p.getId())) {
                                                rolePermissionRepository
                                                                .save(new RolePermission(gestionnaireMutuelle, p));
                                        }
                                }
                        }

                        // AGENT_CENTRE = permissions CENTRES
                        for (Permission p : allPerms) {
                                if (p.getCode().startsWith("centre.")) {
                                        if (!rolePermissionRepository.existsByRoleIdAndPermissionId(agentCentre.getId(),
                                                        p.getId())) {
                                                rolePermissionRepository.save(new RolePermission(agentCentre, p));
                                        }
                                }
                        }

                        // =====================================================
                        // 4️⃣ UTILISATEUR SUPER ADMIN INITIAL
                        // =====================================================

                        // -----------------------------
                        // 4️⃣ Seed utilisateurs initiaux
                        // -----------------------------
                        if (userRepository.count() == 0) {

                                User superAdminUser = new User();
                                superAdminUser.setId(UUID.randomUUID());
                                superAdminUser.setUsername("superadmin");
                                superAdminUser.setEmail("superadmin@mutuelles.bf");
                                superAdminUser.setPasswordHash(passwordEncoder.encode("SuperAdmin123!"));
                                superAdminUser.setNom("Super");
                                superAdminUser.setPrenom("Admin");
                                superAdminUser.setRole(superAdmin); // ✅ CORRECT
                                superAdminUser.setStatut(StatutUser.ACTIF);
                                superAdminUser.setEmailVerifie(true);
                                userRepository.save(superAdminUser);

                                User adminDgpsUser = new User();
                                adminDgpsUser.setId(UUID.randomUUID());
                                adminDgpsUser.setUsername("admindgps");
                                adminDgpsUser.setEmail("admindgps@mutuelles.bf");
                                adminDgpsUser.setPasswordHash(passwordEncoder.encode("AdminDGPS123!"));
                                adminDgpsUser.setNom("Admin");
                                adminDgpsUser.setPrenom("DGPS");
                                adminDgpsUser.setRole(adminDGPS);
                                adminDgpsUser.setStatut(StatutUser.ACTIF);
                                adminDgpsUser.setEmailVerifie(true);
                                userRepository.save(adminDgpsUser);

                                User gestionnaire = new User();
                                gestionnaire.setId(UUID.randomUUID());
                                gestionnaire.setUsername("gestionmutuelle");
                                gestionnaire.setEmail("gestion@mutuelles.bf");
                                gestionnaire.setPasswordHash(passwordEncoder.encode("Mutuelle123!"));
                                gestionnaire.setNom("Gestionnaire");
                                gestionnaire.setPrenom("Mutuelle");
                                gestionnaire.setRole(gestionnaireMutuelle);
                                gestionnaire.setStatut(StatutUser.ACTIF);
                                gestionnaire.setEmailVerifie(true);
                                userRepository.save(gestionnaire);
                        }

                        // =====================================================
                        // 4️⃣.1 UTILISATEURS COTEMS
                        // =====================================================

                        // Vérifier si des utilisateurs avec le rôle SECRETARIAT_COTEMS existent déjà
                        if (!userRepository.existsByRole(secretariatCotems) && !userRepository.existsByEmail("secretariat@gmail.com")) {
                                User secretariat = new User();
                                secretariat.setId(UUID.randomUUID());
                                secretariat.setUsername("secretariat");
                                secretariat.setEmail("secretariat@gmail.com");
                                secretariat.setPasswordHash(passwordEncoder.encode("password01"));
                                secretariat.setNom("Secrétariat");
                                secretariat.setPrenom("COTEMS");
                                secretariat.setRole(secretariatCotems);
                                secretariat.setStatut(StatutUser.ACTIF);
                                secretariat.setEmailVerifie(true);
                                userRepository.save(secretariat);
                                System.out.println("✅ Utilisateur SECRETARIAT_COTEMS créé");
                        } else {
                                System.out.println(
                                                "ℹ️  Des utilisateurs avec le rôle SECRETARIAT_COTEMS ou email secretariat@gmail.com existent déjà");
                        }

                        // Vérifier si des utilisateurs avec le rôle UTILISATEUR_COTEMS existent déjà
                        if (!userRepository.existsByRole(utilisateurCotems)) {
                                if (!userRepository.existsByEmail("cotem1@gmail.com")) {
                                        User cotem1 = new User();
                                        cotem1.setId(UUID.randomUUID());
                                        cotem1.setUsername("cotem1");
                                        cotem1.setEmail("cotem1@gmail.com");
                                        cotem1.setPasswordHash(passwordEncoder.encode("password01"));
                                        cotem1.setNom("Utilisateur");
                                        cotem1.setPrenom("COTEM 1");
                                        cotem1.setRole(utilisateurCotems);
                                        cotem1.setStatut(StatutUser.ACTIF);
                                        cotem1.setEmailVerifie(true);
                                        userRepository.save(cotem1);
                                }

                                if (!userRepository.existsByEmail("cotem2@gmail.com")) {
                                        User cotem2 = new User();
                                        cotem2.setId(UUID.randomUUID());
                                        cotem2.setUsername("cotem2");
                                        cotem2.setEmail("cotem2@gmail.com");
                                        cotem2.setPasswordHash(passwordEncoder.encode("password01"));
                                        cotem2.setNom("Utilisateur");
                                        cotem2.setPrenom("COTEM 2");
                                        cotem2.setRole(utilisateurCotems);
                                        cotem2.setStatut(StatutUser.ACTIF);
                                        cotem2.setEmailVerifie(true);
                                        userRepository.save(cotem2);
                                }

                                System.out.println("✅ Utilisateurs UTILISATEUR_COTEMS traités");
                        } else {
                                System.out.println(
                                                "ℹ️  Des utilisateurs avec le rôle UTILISATEUR_COTEMS existent déjà");
                        }

                        // =====================================================
                        // 4️⃣.2 UTILISATEUR VALIDATEUR_AGREMENT
                        // =====================================================

                        // Vérifier si des utilisateurs avec le rôle VALIDATEUR_AGREMENT existent déjà
                        if (!userRepository.existsByRole(validateurAgrement)) {
                                User validateur = new User();
                                validateur.setId(UUID.randomUUID());
                                validateur.setUsername("validateur");
                                validateur.setEmail("validateur@gmail.com");
                                validateur.setPasswordHash(passwordEncoder.encode("password01"));
                                validateur.setNom("Validateur");
                                validateur.setPrenom("Agrément");
                                validateur.setRole(validateurAgrement);
                                validateur.setStatut(StatutUser.ACTIF);
                                validateur.setEmailVerifie(true);
                                userRepository.save(validateur);
                                System.out.println("✅ Utilisateur VALIDATEUR_AGREMENT créé");
                        } else {
                                System.out.println(
                                                "ℹ️  Des utilisateurs avec le rôle VALIDATEUR_AGREMENT existent déjà");
                        }

                        // =====================================================
                        // 5️⃣ RÉGIONS DU BURKINA FASO
                        // =====================================================

                        if (regionRepository.count() == 0) {
                                List<Region> regions = List.of(
                                                createRegion("Bankui", "Dédougou"),
                                                createRegion("Djôrô", "Gaoua"),
                                                createRegion("Goulmou", "Fada N'Gourma"),
                                                createRegion("Guiriko", "Bobo-Dioulasso"),
                                                createRegion("Kadiogo", "Ouagadougou"),
                                                createRegion("Kuilsé", "Kaya"),
                                                createRegion("Liptako", "Dori"),
                                                createRegion("Nando", "Koudougou"),
                                                createRegion("Nakambé", "Tenkodogo"),
                                                createRegion("Nazinon", "Manga"),
                                                createRegion("Oubri", "Ziniaré"),
                                                createRegion("Sirba", "Bogandé"),
                                                createRegion("Soum", "Djibo"),
                                                createRegion("Tannounyan", "Banfora"),
                                                createRegion("Tapoa", "Diapaga"),
                                                createRegion("Sourou", "Tougan"),
                                                createRegion("Yaadga", "Ouahigouya"));
                                regionRepository.saveAll(regions);
                                System.out.println("✅ 17 Régions du Burkina Faso créées");
                        }

                        // =====================================================
                        // 6️⃣ PROVINCES DU BURKINA FASO
                        // =====================================================

                        // COMMENTÉ - Les provinces doivent être gérées manuellement depuis l'interface
                        /*
                         * if (provinceRepository.count() == 0) {
                         * List<Province> provinces = List.of(
                         * createProvince("Balé"),
                         * createProvince("Banwa"),
                         * createProvince("Bam"),
                         * createProvince("Bazèga"),
                         * createProvince("Bougouriba"),
                         * createProvince("Boulgou"),
                         * createProvince("Boulkiemdé"),
                         * createProvince("Comoé"),
                         * createProvince("Gnagna"),
                         * createProvince("Gourma"),
                         * createProvince("Houet"),
                         * createProvince("Ioba"),
                         * createProvince("Kénédougou"),
                         * createProvince("Komondjari"),
                         * createProvince("Kompienga"),
                         * createProvince("Kouritenga"),
                         * createProvince("Koulpélogo"),
                         * createProvince("Loroum"),
                         * createProvince("Namentenga"),
                         * createProvince("Nayala"),
                         * createProvince("Oudalan"),
                         * createProvince("Passoré"),
                         * createProvince("Poni"),
                         * createProvince("Sanguié"),
                         * createProvince("Séno"),
                         * createProvince("Sissili"),
                         * createProvince("Tuy"),
                         * createProvince("Yagha"),
                         * createProvince("Yatenga"),
                         * createProvince("Ziro"),
                         * createProvince("Zoundwéogo"),
                         * createProvince("Sandbondtenga"),
                         * createProvince("Bassitenga"),
                         * createProvince("Djelgodji"),
                         * createProvince("Kossin"),
                         * createProvince("Dyamongou"),
                         * createProvince("Karo-Peli"),
                         * createProvince("Ganzourgou"),
                         * createProvince("Kourwéogo"),
                         * createProvince("Zondoma"),
                         * createProvince("Toma"),
                         * createProvince("Banfora"),
                         * createProvince("Sindou"),
                         * createProvince("Diébougou"),
                         * createProvince("Dano"),
                         * createProvince("Batié"));
                         * provinceRepository.saveAll(provinces);
                         * System.out.println("✅ 47 Provinces du Burkina Faso créées");
                         * }
                         */

                        // =====================================================
                        // 8️⃣ COMMUNES DU BURKINA FASO (exemple)
                        // =====================================================

                        // COMMENTÉ - Les communes doivent être gérées manuellement depuis l'interface
                        /*
                         * if (communeRepository.count() == 0) {
                         * List<Commune> communes = List.of(
                         * createCommune("Ouagadougou", "urbaine"),
                         * createCommune("Bobo-Dioulasso", "urbaine"),
                         * createCommune("Koudougou", "urbaine"),
                         * createCommune("Ouahigouya", "urbaine"),
                         * createCommune("Banfora", "urbaine"),
                         * createCommune("Saaba", "rurale"),
                         * createCommune("Ziniaré", "rurale"),
                         * createCommune("Pabré", "rurale"),
                         * createCommune("Boussé", "rurale"),
                         * createCommune("Korsimoro", "rurale"));
                         * communeRepository.saveAll(communes);
                         * System.out.println("✅ Communes de démonstration créées");
                         * }
                         */

                        // =====================================================
                        // 7️⃣ PARAMÈTRES SYSTÈME - SUPPRIMÉ
                        // =====================================================
                        // Les paramètres sont maintenant gérés via configuration_application

                        // =====================================================
                        // 8️⃣ PACKS (INDIVIDUEL, FAMILLE, GROUPE)
                        // =====================================================

                        System.out.println("✅ Seed sécurité COMPLET – prêt production");
                };
        }

        private Region createRegion(String nom, String chefLieu) {
                Region region = new Region();
                region.setNom(nom);
                region.setCode(chefLieu);
                return region;
        }

        private Province createProvince(String nom) {
                Province province = new Province();
                province.setNom(nom);
                return province;
        }

        private Commune createCommune(String nom, String type) {
                Commune commune = new Commune();
                commune.setNom(nom);
                // Le champ 'type' a été supprimé (obsolète)
                return commune;
        }

}
