package linstezh.businessLogicObjects.ActiveExperiment;

public enum EvalType {
    YES,
    NO,
    NULL;

    @Override
    public String toString() {
        return switch (this.ordinal()) {
            case 0 -> "yes";
            case 1 -> "no";
            case 2 -> "NA";
            default -> null;
        };
    }

    public static EvalType fromString(String str){
        return switch (str.toUpperCase()) {
            case "YES" -> EvalType.YES;
            case "NO" -> EvalType.NO;
            case "NULL", "NA" -> EvalType.NULL;
            default -> null;
        };
    }
}
