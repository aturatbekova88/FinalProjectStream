package dao.daoImpl;

import base.Database;
import base.GenId;
import dao.HospitalDao;
import dao.PatientDao;
import models.Hospital;
import models.Patient;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class PatientDaoImpl implements PatientDao {

    @Override
    public String addPatientsToHospital(Long id, List<Patient> patients) {
        Hospital hospital = Database.hospitals.stream()
                .filter(h -> h.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (hospital == null) return "Hospital not found";
        patients.stream().forEach(patient -> patient.setId(GenId.getPatientId(id)));
        hospital.getPatients().addAll(patients);
        return "Patients added: " + patients.size();
    }

    @Override
    public Patient getPatientById(Long hospitalId, Long id) {
        return Database.hospitals.stream()
                .filter(h -> h.getId().equals(hospitalId))
                .flatMap(h -> h.getPatients().stream())
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public Map<Long, Patient> getPatientByAge(Long hospitalId, Integer age) {
        if (hospitalId == null) {
            return Map.of();
        }
        return Database.hospitals.stream()
                .filter(h -> h.getId() != null && h.getId().equals(hospitalId))
                .flatMap(h -> {
                    if (h.getPatients() == null) return Stream.empty();
                    return h.getPatients().stream();
                })
                .filter(p -> p.getId() != null)
                .collect(Collectors.toMap(
                        Patient::getId,
                        p -> p,
                        (existing, replacement) -> existing
                ));
    }

    @Override
    public List<Patient> sortPatientsByAge(Long hospitalId, String ascOrDesc) {
        if (ascOrDesc.equalsIgnoreCase("asc")) {
            return Database.hospitals.stream()
                    .filter(h -> h.getId().equals(hospitalId)).findFirst().get().getPatients().stream().sorted(Comparator.comparing(Patient::getAge)).toList();
        }
        if (ascOrDesc.equalsIgnoreCase("desc")) {
            return Database.hospitals.stream()
                    .filter(h -> h.getId().equals(hospitalId)).findFirst().get().getPatients().stream().sorted(Comparator.comparing(Patient::getAge).reversed()).toList();
        }
        return null;
    }

    @Override
    public String add(Long hospitalId, Patient patient) {
        Hospital hospital = Database.hospitals.stream()
                .filter(h -> h.getId().equals(hospitalId))
                .findFirst()
                .orElse(null);
        assert hospital != null;
        hospital.getPatients().add(patient);
        return "Успешно добвален!";
    }

    @Override
    public void removeById(Long hospitalId, Long id) {
        Database.hospitals.stream()
                .filter(h -> h.getId().equals(hospitalId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public String updateById(Long hospitalId, Long id, Patient patient) {
        Database.hospitals.stream()
                .filter(h -> h.getId().equals(hospitalId))
                .flatMap(h -> h.getPatients().stream())
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .ifPresent(p -> {
                    p.setLastName(patient.getLastName());
                    p.setAge(patient.getAge());
                });
        return "Успешно обнавлено!";
    }
}
