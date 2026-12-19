package mybengkel.model;

/** Pelanggan member: diskon 10%, batas 10 unit per nota. */
public class Member extends Pelanggan {

    private String noMember;

    public Member() {
        super();
    }

    public Member(int id, String nama, String noHp, String noMember) {
        super(id, nama, noHp);
        setNoMember(noMember);
    }

    @Override
    public String getJenis() {
        return "MEMBER";
    }

    @Override
    public int getPersenDiskon() {
        return 10;
    }

    @Override
    public int getBatasItem() {
        return 10;
    }

    @Override
    public String getNoMember() {
        return noMember;
    }

    public void setNoMember(String noMember) {
        if (noMember == null || !noMember.trim().matches("MBR-[0-9]{3,6}")) {
            throw new IllegalArgumentException("No. member harus berformat MBR-xxx (contoh: MBR-001).");
        }
        this.noMember = noMember.trim();
    }
}
