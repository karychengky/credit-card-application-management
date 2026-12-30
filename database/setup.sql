
USE master;
GO

IF DB_ID(N'TESTDB') IS NULL
    EXEC(N'CREATE DATABASE [TESTDB]');
GO

USE TESTDB;
GO

-- Create the table only if it does not already exist.
IF OBJECT_ID(N'dbo.credit_card_applications', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.credit_card_applications (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        applicant_name NVARCHAR(100) NOT NULL,
        country_code CHAR(2) NOT NULL,
        card_type VARCHAR(20) NOT NULL,
        status VARCHAR(30) NOT NULL
            DEFAULT 'PENDING_VERIFICATION',
        creation_timestamp DATETIME2 NOT NULL
            DEFAULT (DATEADD(HOUR, 8, SYSUTCDATETIME())),
        update_timestamp DATETIME2 NOT NULL
            DEFAULT (DATEADD(HOUR, 8, SYSUTCDATETIME())),
        CONSTRAINT CK_CARD_TYPE CHECK (
            card_type IN ('STANDARD', 'GOLD', 'PLATINUM')
        ),
        CONSTRAINT CK_APPLICATION_STATUS CHECK (
            status IN (
                'PENDING_VERIFICATION',
                'PENDING_APPROVAL',
                'APPROVED',
                'REJECTED'
            )
        )
    );
END;
GO

-- Populate an empty table with fictional data for pagination tests.
IF NOT EXISTS (SELECT 1 FROM dbo.credit_card_applications)
BEGIN
    DECLARE @i INT = 1;

    WHILE @i <= 25
    BEGIN
        INSERT INTO dbo.credit_card_applications (
            applicant_name, country_code, card_type
        )
        VALUES (
            CONCAT('Applicant ', @i),
            'MY',
            CASE @i % 3
                WHEN 0 THEN 'STANDARD'
                WHEN 1 THEN 'GOLD'
                ELSE 'PLATINUM'
            END
        );

        SET @i = @i + 1;
    END;
END;
GO

-- Verify initialization.
SELECT COUNT(*) AS total_applications
FROM dbo.credit_card_applications;
GO
